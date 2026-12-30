import com.unionarena.sandbox.DuelSession;
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.security.SecureRandom;

/** Room relay for the Android game. Rooms live in memory for up to two idle hours. */
public final class RoomServer {
    static final Map<String,Room> rooms=new HashMap<>();
    static final SecureRandom random=new SecureRandom();
    static final String alphabet="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    static final Set<String> actions=Set.of("PICK","DRAW","ADV","PLAY","MOVE","EFFECT","RAID","DOUBLE","ATTACK","SURRENDER");
    static final class Room {
        final List<String> tokens=new ArrayList<>(),events=new ArrayList<>();
        final List<Integer> decks=new ArrayList<>();
        final List<String> names=new ArrayList<>(),avatars=new ArrayList<>();
        DuelSession duel;
        final boolean[] confirmed=new boolean[2];
        boolean listed,ended;int rules;
        final int seed=random.nextInt(Integer.MAX_VALUE);
        long updated=System.currentTimeMillis();
    }
    static String code() {
        StringBuilder s=new StringBuilder();
        for(int i=0;i<6;i++)s.append(alphabet.charAt(random.nextInt(alphabet.length())));
        return s.toString();
    }
    static String token() {
        byte[] b=new byte[24];random.nextBytes(b);return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
    static Map<String,String> form(String body) throws Exception {
        Map<String,String> m=new HashMap<>();
        for(String pair:body.split("&")) {
            String[] kv=pair.split("=",2);
            if(kv.length==2)m.put(URLDecoder.decode(kv[0],StandardCharsets.UTF_8),
                URLDecoder.decode(kv[1],StandardCharsets.UTF_8));
        }
        return m;
    }
    static String quote(String s) {
        StringBuilder b=new StringBuilder("\"");
        for(char c:s.toCharArray()) {
            if(c=='"' || c=='\\')b.append('\\').append(c);
            else if(c<32)b.append(String.format("\\u%04x",(int)c));
            else b.append(c);
        }
        return b.append('"').toString();
    }
    static String name(Map<String,String> d) {
        String n=d.getOrDefault("name","Jogador").trim().replaceAll("[\\p{Cntrl}]","");
        return n.isEmpty()?"Jogador":n.substring(0,Math.min(24,n.length()));
    }
    static String avatar(Map<String,String> d) {
        String a=d.getOrDefault("avatar","");
        if(a.length()>24000)return "";
        try {if(!a.isEmpty())Base64.getDecoder().decode(a);return a;}
        catch(IllegalArgumentException e){return "";}
    }
    static String profile(Room r,int i) {
        return "{\"name\":"+quote(r.names.get(i))+",\"avatar\":"+quote(r.avatars.get(i))+"}";
    }
    static String profiles(Room r) {
        StringJoiner j=new StringJoiner(",","[","]");
        for(int i=0;i<r.names.size();i++)j.add(profile(r,i));return j.toString();
    }
    static String listRooms(long now,int rules) {
        StringJoiner j=new StringJoiner(",","{\"rules\":702,\"privateRules\":807,\"lobbyRules\":1070,\"shunsuiRules\":1071,\"exeedRules\":1340,\"wdrRules\":1527,\"rooms\":[","]}");
        for(var e:rooms.entrySet()) {
            Room r=e.getValue();
            if(r.rules==rules && r.listed && r.tokens.size()==1 && now-r.updated<600000)
                j.add("{\"code\":"+quote(e.getKey())+",\"deck\":"+r.decks.get(0)+",\"host\":"+profile(r,0)+"}");
        }
        return j.toString();
    }
    static String error(String s){return "{\"error\":\""+s+"\"}";}
    static synchronized String request(String path,Map<String,String> d) {
        long now=System.currentTimeMillis();
        rooms.values().removeIf(r->now-r.updated>7200000);
        if(path.equals("/list"))return listRooms(now,Integer.parseInt(d.getOrDefault("rules","0")));
        if(path.equals("/create")) {
            int deck=Integer.parseInt(d.getOrDefault("deck","-1"));
            if(deck<0 || deck>("1527".equals(d.get("rules"))?4:("1071".equals(d.get("rules"))||"1340".equals(d.get("rules")))?3:("807".equals(d.get("rules"))||"1070".equals(d.get("rules")))?2:1) || rooms.size()>=500)return error("Deck invalido ou salas ocupadas");
            String code;do{code=code();}while(rooms.containsKey(code));
            Room r=new Room();String token=token();r.tokens.add(token);r.decks.add(deck);r.names.add(name(d));r.avatars.add(avatar(d));r.listed="1".equals(d.get("listed"));r.rules=Integer.parseInt(d.getOrDefault("rules","0"));rooms.put(code,r);
            return "{\"code\":\""+code+"\",\"token\":\""+token+"\",\"seat\":0}";
        }
        String code=d.getOrDefault("code","").toUpperCase(Locale.ROOT);
        Room r=rooms.get(code);if(r==null)return error("Sala nao encontrada");
        if(path.equals("/join")) {
            int deck=Integer.parseInt(d.getOrDefault("deck","-1"));
            if(r.rules!=Integer.parseInt(d.getOrDefault("rules","0")) || deck<0 || deck>("1527".equals(d.get("rules"))?4:("1071".equals(d.get("rules"))||"1340".equals(d.get("rules")))?3:("807".equals(d.get("rules"))||"1070".equals(d.get("rules")))?2:1) || r.tokens.size()!=1)return error("Sala cheia ou deck invalido");
            String token=token();r.tokens.add(token);r.decks.add(deck);r.names.add(name(d));r.avatars.add(avatar(d));r.updated=now;
            if(r.rules==807||r.rules==1070||r.rules==1071||r.rules==1340||r.rules==1527)r.duel=new DuelSession(r.decks.get(0),deck,random.nextLong());
            return "{\"code\":\""+code+"\",\"token\":\""+token+"\",\"seat\":1}";
        }
        int seat=r.tokens.indexOf(d.get("token"));if(seat<0)return error("Sessao invalida");
        if(path.equals("/leave") && (r.tokens.size()==1 || r.rules==1070 || r.rules==1071||r.rules==1340||r.rules==1527)){rooms.remove(code);return "{\"ok\":true}";}
        r.updated=now;
        int after=Integer.parseInt(d.getOrDefault("after","0"));
        if((r.rules==1070||r.rules==1071||r.rules==1340||r.rules==1527) && path.equals("/confirm")) {
            if(r.tokens.size()!=2)return error("Aguardando jogador");
            r.confirmed[seat]=true;return "{\"ok\":true}";
        }
        if((r.rules==1070||r.rules==1071||r.rules==1340||r.rules==1527) && r.tokens.size()==2 && !(r.confirmed[0]&&r.confirmed[1])) {
            if(path.equals("/poll"))return "{\"ready\":false,\"preview\":true,\"decks\":"+r.decks+
                ",\"confirmed\":"+Arrays.toString(r.confirmed)+",\"profiles\":"+profiles(r)+"}";
            return error("Aguardando confirmacao");
        }
        if(r.duel!=null) {
            int rev=r.duel.revision();
            if(after<0||after>rev)return error("Sequencia invalida");
            if(path.equals("/poll")){
                boolean full=after!=rev||"1".equals(d.get("full"));
                return "{\"ready\":true,\"decks\":"+r.decks+",\"revision\":"+rev+
                    ",\"ended\":"+r.duel.ended()+("1".equals(d.get("profiles"))?",\"profiles\":"+profiles(r):"")+
                    (full?",\"view\":"+quote(r.duel.view(seat)):"")+"}";
            }
            if(path.equals("/event")){
                String raw=d.getOrDefault("args","");
                if(raw.length()>48||rev>=10000)return error("Pedido invalido");
                try{
                    int[] values=raw.isEmpty()?new int[0]:Arrays.stream(raw.split(",",-1)).mapToInt(Integer::parseInt).toArray();
                    r.duel.accept(seat,after,d.getOrDefault("action",""),values);
                    return "{\"ok\":true}";
                }catch(IllegalArgumentException|IndexOutOfBoundsException ex){return error("Jogada invalida ou partida atualizada");}
            }
            return error("Rota desconhecida");
        }
        if(after<0 || after>r.events.size())return error("Sequencia invalida");
        if(path.equals("/poll"))
            return "{\"ready\":"+(r.decks.size()==2)+",\"decks\":"+r.decks+",\"seed\":"+r.seed+
                ("1".equals(d.get("profiles"))?",\"profiles\":"+profiles(r):"")+",\"events\":["+String.join(",",r.events.subList(after,r.events.size()))+"]}";
        if(path.equals("/event")) {
            String action=d.getOrDefault("action","");
            if(r.ended || r.decks.size()!=2 || after!=r.events.size() || !actions.contains(action) || r.events.size()>=10000)
                return error("A partida mudou. Atualize a mesa");
            String raw=d.getOrDefault("args","");
            String[] parts=raw.isEmpty()?new String[0]:raw.split(",",-1);
            if(parts.length>4)return error("Acao invalida");
            List<Integer> args=new ArrayList<>();
            for(String part:parts){int n=Integer.parseInt(part);if(n< -1 || n>200)return error("Acao invalida");args.add(n);}
            if(action.equals("SURRENDER")){if(!args.isEmpty())return error("Acao invalida");r.ended=true;}
            r.events.add("{\"seat\":"+seat+",\"action\":\""+action+"\",\"args\":"+args+"}");
            return "{\"ok\":true}";
        }
        return error("Rota desconhecida");
    }
    public static void main(String[] args)throws Exception {
        int port=Integer.parseInt(System.getenv().getOrDefault("PORT","8080"));
        start(new InetSocketAddress(port),Executors.newCachedThreadPool());
        System.out.println("Union Arena rooms: "+port);
    }
    static HttpServer start(InetSocketAddress address,Executor pool)throws IOException{
        HttpServer server=HttpServer.create(address,0);
        server.createContext("/",exchange->{
            if(exchange.getRequestMethod().equals("GET") && exchange.getRequestURI().getPath().equals("/")) {
                byte[] page="Union Arena Sandbox - servidor online".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type","text/plain; charset=utf-8");
                exchange.sendResponseHeaders(200,page.length);
                try(OutputStream out=exchange.getResponseBody()){out.write(page);}
                finally{exchange.close();}
                return;
            }
            String response;int status=200;
            try {
                if(!exchange.getRequestMethod().equals("POST"))throw new IllegalArgumentException();
                byte[] body=exchange.getRequestBody().readNBytes(32769);
                if(body.length>32768)throw new IllegalArgumentException();
                response=request(exchange.getRequestURI().getPath(),form(new String(body,StandardCharsets.UTF_8)));
                if(response.contains("\"error\""))status=409;
            } catch(Exception e){status=400;response=error("Pedido invalido");}
            byte[] bytes=response.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");
            exchange.sendResponseHeaders(status,bytes.length);
            try(OutputStream out=exchange.getResponseBody()){out.write(bytes);}
            finally{exchange.close();}
        });
        server.setExecutor(pool);server.start();return server;
    }
}
