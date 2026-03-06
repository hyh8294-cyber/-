package weapon;

import entity.Player;
import system.Upgrade;
import system.UpgradeManager;
import view.GameFrame;

public class Shotgun extends Weapon{
	private int screenWidth, screenHeight;
	
	public Shotgun(Player player, int screenWidth, int screenHeight, UpgradeManager upgradeManager){
		super(player);
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.upgradeManager = upgradeManager;

        // 샷건 상태(MAX) 초기화
        this.weaponId = 2;
        this.isSelected = false;
        this.damage = 100.0;           
        this.FIRECOOLTIMER = 1.5;      
        this.bulletSpeed = 900.0;      
        this.RELOADTIME = 4.0;        
        this.BULLETMAXSIZE = 8;        
        
        // 샷건 상태 초기화
        this.currentBullet = BULLETMAXSIZE;
        this.fireRate = 0.0;
        this.reloadTimer = 0.0;
	}
	
	public void addBullet(double mouseX, double mouseY) {
		// 발사 시작점 (플레이어 중심)
	    double startX = this.player.getWorldX() + player.getHitBoxWidth()/2;
	    double startY = this.player.getWorldY() + player.getHitBoxHeight()/2;
	    
	    // 타겟과의 거리 및 각도 계산
	    double deltaX = mouseX - startX;
	    double deltaY = mouseY - startY;
	    double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);
	    
	    // 최소 거리 보정
	    final double MIN_DISTANCE_FOR_ANGLE = 50.0; 
	    if (distance < MIN_DISTANCE_FOR_ANGLE) {
	        double ratio = MIN_DISTANCE_FOR_ANGLE / distance;
	        deltaX *= ratio;
	        deltaY *= ratio;
	    }
	    
	    // 중심 각도
	    double centerAngle = Math.atan2(deltaY, deltaX); 

	    // 각 방향 각도
	    double spreadAngle = 0.087; // 5도
	    double[] offsets = {-2 * spreadAngle, -1 * spreadAngle, 0, spreadAngle, 2 * spreadAngle};
	    
	    // 각 각도마다 총알 생성
	    for(double offset : offsets) {
	        double Angle = centerAngle + offset; 
	        double targetX = startX + 1000 * Math.cos(Angle); 
	        double targetY = startY + 1000 * Math.sin(Angle);
	        
	        bulletList.add(new Bullet(startX, startY, targetX, targetY, damage*upgradeDamageMultiplier, bulletSpeed, screenWidth, screenHeight));
	    }
	}
	
	// 샷건 렌더팅
	public void update(double deltaTime) {
	    super.update(deltaTime); 
	}

	
}

