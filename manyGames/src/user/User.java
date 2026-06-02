package user;

public class User {
    private final String id;
    private final String password;
    private final String nickname;
    private int omokWin;
    private int omokLose;
    private int blackjackWin;
    private int blackjackDraw;
    private int blackjackLose;
    private long reactionBest;
    
    public int getOmokWin() { return omokWin; }
    public int getOmokLose() { return omokLose;}
    public int getBlackjackWin() {return blackjackWin;}
    public int getBlackjackDraw() {return blackjackDraw;}
    public int getBlackjackLose() {return blackjackLose;}
    
    public String getReactionBestText() {
    	if (reactionBest == -1) 
    		return "최고 기록 없음";
    	
    	return "최고 기록 " + reactionBest + "ms";
    }
    
    

    public User(String id, String password, String nickname) {
        this(id, password, nickname, 0, 0, 0, 0, 0, -1);
    }
    
    public User(String id, String password, String nickname,
    		int omokWin, int omokLose, int blackjackWin,
    		int blackjackDraw, int blackjackLose, long reactionBest) {
    	this.id = id;
    	this.password = password;
    	this.nickname = nickname;
    	this.omokWin = omokWin;
    	this.omokLose = omokLose;
    	this.blackjackWin = blackjackWin;
    	this.blackjackDraw = blackjackDraw;
    	this.blackjackLose = blackjackLose;
    	this.reactionBest = reactionBest;
    }

    public String getId() {
        return id;
    }

    public String getPassword() {
        return password;
    }

    public String getNickname() {
        return nickname;
    }
    
    public void addOmokWin() {
    	omokWin++;
    }
    
    public void addOmokLose() {
    	omokLose++;
    }
    
    public void addBlackjackWin() {
    	blackjackWin++;
    }
    
    public void addBlackjackDraw() {
    	blackjackDraw++;
    }

    public void addBlackjackLose() {
    	blackjackLose++;
    }
    
    public void updateReactionBest(long record) {
    	if(reactionBest == -1 || record < reactionBest) 
    		reactionBest = record;
    }
    
    public String toFileLine() {
        return id + "," + password + "," + nickname + "," 
        		+ omokWin + "," + omokLose + "," + blackjackWin + "," 
        		+ blackjackDraw + "," + blackjackLose + "," + reactionBest ;
    }

    public static User fromFileLine(String line) {
        String[] info = line.split(",");
        if (info.length == 3) {
            return new User(info[0], info[1], info[2]);
        }
        
        if (info.length == 9) {
        	try {
        		return new User(
        				info[0],
        				info[1],
        				info[2],
        				Integer.parseInt(info[3]),
        				Integer.parseInt(info[4]),
        				Integer.parseInt(info[5]),
        				Integer.parseInt(info[6]),
        				Integer.parseInt(info[7]),
        				Long.parseLong(info[8]));
        	} catch (NumberFormatException e) {
        		return null;
        	}
        }
        return null;
    }
}
