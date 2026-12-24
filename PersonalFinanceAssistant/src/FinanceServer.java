import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.io.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

/** Local web adapter. Reuses the four existing financial modules. */
public class FinanceServer {
    private Account account = new Account(1, "Main account", BigDecimal.ZERO);
    private BudgetManager budgets = new BudgetManager();
    private final List<FinancialGoal> goals = new ArrayList<>();
    private final SpendingAnalyzer analyzer = new SpendingAnalyzer(new ThresholdAnalysis(new BigDecimal("500")));
    private final SavingsAdvisor advisor = new SavingsAdvisor(new BudgetBasedRecommendationStrategy());
    private TransactionCategorizationStrategy categorizationStrategy = new RuleBasedCategorizationStrategy();
    private int nextId = 1;
    public static void main(String[] args) throws IOException {
        FinanceServer app = new FinanceServer();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", app::handle);
        server.start();
        System.out.println("Open http://localhost:8080 in your browser. Stop with Ctrl+C.");
    }
    private void handle(HttpExchange e) throws IOException {
        try {
            String path = e.getRequestURI().getPath();
            if (path.equals("/api/state") && e.getRequestMethod().equals("GET")) {
                send(e, 200, "application/json", state());
            } else if (path.equals("/api/action") && e.getRequestMethod().equals("POST")) {
                String origin = e.getRequestHeaders().getFirst("Origin");
                if (origin != null && !origin.equals("http://localhost:8080") && !origin.equals("http://127.0.0.1:8080")) { send(e,403,"text/plain","Forbidden"); return; }
                byte[] body = e.getRequestBody().readNBytes(16385);
                if (body.length > 16384) throw new IllegalArgumentException("Input too long");
                Map<String,String> p = new HashMap<>();
                for (String pair : new String(body, StandardCharsets.UTF_8).split("&")) {
                    String[] kv = pair.split("=",2);
                    if(kv.length==2) p.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8), URLDecoder.decode(kv[1], StandardCharsets.UTF_8));
                }
                action(p); send(e,200,"application/json",state());
            } else if (e.getRequestMethod().equals("GET") && Set.of("/","/index.html","/style.css","/script.js").contains(path)) {
                String file = path.equals("/") ? "index.html" : path.substring(1);
                String type = file.endsWith(".css") ? "text/css" : file.endsWith(".js") ? "text/javascript" : "text/html";
                send(e,200,type,Files.readString(Path.of("web",file)));
            } else send(e,404,"text/plain","Not found");
        } catch (RuntimeException ex) { send(e,400,"application/json",obj("error",ex.getMessage()==null?"Invalid input":ex.getMessage())); }
        finally { e.close(); }
    }
    private void action(Map<String,String> p) {
        switch(p.getOrDefault("action","")) {
            case "income", "expense" -> {
                BigDecimal amount = new BigDecimal(p.get("amount"));
                LocalDate date = LocalDate.parse(p.get("date"));
                String input = p.getOrDefault("category", "").trim();
                Category category = input.isEmpty() ? null : Category.valueOf(input);
                Transaction t = FinanceOperations.transaction(p.get("action").equals("income"), nextId, amount, date, p.get("description"), category, categorizationStrategy);
                account.addTransaction(t); nextId++;
            }
            case "budget" -> budgets.addBudget(new Budget(Category.valueOf(p.get("category")),YearMonth.parse(p.get("month")),new BigDecimal(p.get("limit"))));
            case "goal" -> FinanceOperations.addGoal(goals, new FinancialGoal(p.get("name").trim(),new BigDecimal(p.get("target")),new BigDecimal(p.get("saved"))));
            case "addSavings" -> FinanceOperations.addSavings(goals, p.get("name").trim(), new BigDecimal(p.get("amount")));
            case "categorization" -> categorizationStrategy = switch(p.get("mode")) {case "automatic" -> new RuleBasedCategorizationStrategy(); case "manual" -> new ManualCategorizationStrategy(); default -> throw new IllegalArgumentException("Unknown strategy");};
            case "strategy" -> advisor.setRecommendationStrategy(switch(p.get("strategy")) {case "budget" -> new BudgetBasedRecommendationStrategy(); case "goal" -> new GoalBasedRecommendationStrategy(); default -> throw new IllegalArgumentException("Unknown strategy");});
            default -> throw new IllegalArgumentException("Unknown action");
        }
    }
    private String state() {
        List<Transaction> ts = account.getTransactions();
        List<String> transactions = new ArrayList<>(), bs = new ArrayList<>(), gs = new ArrayList<>(), cats = new ArrayList<>(), alerts = new ArrayList<>(), advice = new ArrayList<>();
        for(Transaction t:ts) transactions.add(obj("date",t.getDate(),"description",t.getDescription(),"category",t.getCategory(),"amount",t.getSignedAmount()));
        for(Category c:Category.values()) cats.add(obj("category",c,"amount",analyzer.totalByCategory(ts,c)));
        for(Budget b:budgets.getBudgets()) { BigDecimal spent=BudgetManager.getTotalSpent(b.getCategory(),b.getMonth(),ts); bs.add(obj("category",b.getCategory(),"month",b.getMonth(),"limit",b.getLimit(),"spent",spent,"usage",b.getUsagePercentage(spent),"remaining",b.getRemaining(spent))); }
        for(FinancialGoal g:goals) gs.add(obj("name",g.getGoalName(),"target",g.getTargetAmount(),"saved",g.getSavedAmount(),"progress",g.getProgressPercentage()));
        List<SpendingAlert> allAlerts = analyzer.analyzeTransactions(ts);
        allAlerts.addAll(analyzer.analyzeBudgets(budgets.getBudgets(), ts));
        for(SpendingAlert a:allAlerts) alerts.add(obj("priority",a.getSeverity(),"message",a.getMessage()));
        for(Recommendation r:advisor.generateRecommendations(budgets.getBudgets(),goals,ts)) advice.add(obj("priority",r.getPriority(),"message",r.getMessage()));
        BigDecimal expenses=analyzer.totalExpenses(ts);
        return obj("balance",account.getBalance(),"income",analyzer.totalIncome(ts),"expenses",expenses,"transactions",transactions,"budgets",bs,"goals",gs,"categories",cats,"alerts",alerts,"advice",advice,"categorization",categorizationStrategy instanceof RuleBasedCategorizationStrategy ? "automatic":"manual","strategy",advisor.getRecommendationStrategy() instanceof GoalBasedRecommendationStrategy ? "goal":"budget");
    }
    private static String obj(Object... pairs) { StringJoiner j=new StringJoiner(",","{","}"); for(int i=0;i<pairs.length;i+=2) j.add(quote(pairs[i])+":"+value(pairs[i+1])); return j.toString(); }
    private static String value(Object v) { if(v instanceof List<?> l) return "["+String.join(",",l.stream().map(Object::toString).toList())+"]"; if(v instanceof BigDecimal b) return b.toPlainString(); return quote(v); }
    private static String quote(Object v) { StringBuilder b=new StringBuilder("\""); for(char c:String.valueOf(v).toCharArray()) { if(c=='"'||c=='\\') b.append('\\').append(c); else if(c<32) b.append(String.format("\\u%04x",(int)c)); else b.append(c); } return b.append('"').toString(); }
    private static void send(HttpExchange e,int status,String type,String body) throws IOException { byte[] bytes=body.getBytes(StandardCharsets.UTF_8); e.getResponseHeaders().set("Content-Type",type+"; charset=utf-8"); e.getResponseHeaders().set("Cache-Control","no-store"); e.sendResponseHeaders(status,bytes.length); e.getResponseBody().write(bytes); }
}
