package system;

public class Upgrade {
	// 카테고리 : 객체
	public enum UpgradeCategory {
		RIFLE, 
        SHOTGUN,  
	    PLAYER, 
	    UTILITY   
	}
	
	// 스탯 : 수정할 스탯
	public enum Stat {
	    DAMAGE,
	    FIRERATE,
	    BULLETMAXSIZE,
	    RELOADTIME,
	    SPEED,
	    MAXHP,
	    DASHCOOLMAX,
	    DASH_SPEED,
	    INVULNDURATION,
	    EXPVALUE,    
	    EXPRADIUS,
	    EXPCOUNT
	}
	
	// 수정 방법
	public enum ValueType{
		ADD,
		MULTIPLE
	}
	
	private UpgradeCategory category;
	private Stat stat;
	private ValueType type;
	private String displayName, description;
	private int currentLevel, maxLevel;
	private double baseValue;

	public Upgrade(UpgradeCategory category, Stat stat, ValueType type,String displayname, String description, double baseValue){
		currentLevel = 0;
		maxLevel = 5;
		this.category = category;
        this.stat = stat;
        this.type = type;
		this.displayName = displayname;
		this.description = description;
		this.baseValue = baseValue;
		if(stat.EXPCOUNT == stat) maxLevel = 1000;
	}
	
	// 반환 메서드
	public UpgradeCategory getCategory() { 
		return category; 
	}
    public Stat getStat() { 
    	return stat; 
    }
    public ValueType getValueType() { 
    	return type; 
    }
    public int getCurrentLevel() { 
    	return currentLevel; 
    }
    public int getMaxLevel() { 
    	return maxLevel; 
    }
    public String getDisplayName() {
        return displayName;
    }
    public String getDescription() {
        return description;
    }
	public double getApplyValue() {
		return baseValue * currentLevel;
	}
	
    // 증강 수치 반환
	public double calculateApplyValue() {
		levelUp();
		return baseValue * currentLevel;
	}
	
	// 증강 레벨업
	public void levelUp() {
        if (currentLevel < maxLevel) {
            currentLevel++;
        }
    }
	
}
