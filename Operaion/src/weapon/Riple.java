package weapon;

import entity.Player;
import system.UpgradeManager;
import view.GameFrame;

public class Riple extends Weapon{
	// 게임 상태 
	private int playerHitBoxWidth, playerHitBoxHeight; 
	private GameFrame gameFrame;
	
	public Riple(Player player, int screenWidth, int screenHeight, UpgradeManager upgradeManager){
		super(player);
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		playerHitBoxWidth = player.getHitBoxWidth();
		playerHitBoxHeight = player.getHitBoxHeight();
		
		// 라이플 상태(MAX) 초기화
		weaponId = 1;
		isSelected = true;
		damage = 100;
		FIRECOOLTIMER = 0.2;
		bulletSpeed = 1200.0;
		RELOADTIME = 2.0;
		BULLETMAXSIZE = 30;
		
		// 라이플 상태 초기화
		fireRate = 0.0;
		currentBullet = BULLETMAXSIZE;
		reloadTimer = 0.0;
		this.upgradeManager = upgradeManager;
	}
	
	// 발사
	public void addBullet(double mouseX, double mouseY) {
		double playerX = this.player.getWorldX();
	    double playerY = this.player.getWorldY();
		bulletList.add(new Bullet(playerX+(playerHitBoxWidth/2), playerY+(playerHitBoxHeight/2), mouseX, mouseY, damage * upgradeDamageMultiplier, bulletSpeed, screenWidth, screenHeight));
	}
	
	// 라이플 업데이트
	public void update(double deltaTime) {
	    super.update(deltaTime);

	}
}
