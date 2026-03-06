package weapon;

import java.awt.Graphics;
import java.util.ArrayList;

import Core.Camera;
import entity.Player;
import system.Upgrade;
import system.UpgradeManager;
import view.GameFrame;

public abstract class Weapon {
	// 무기 기본 능력치
    protected double damage;
    protected double bulletSpeed;
    protected double FIRECOOLTIMER; // 발사 간격 (기본값)
    protected double RELOADTIME;    // 재장전 시간 (기본값)
    protected int BULLETMAXSIZE;    // 최대 탄창 크기

    // 시간 상태 변수
    protected double fireRate;      // 다음 발사까지 남은 시간
    protected double reloadTimer;   // 재장전 종료까지 남은 시간
    protected int currentBullet;
    protected int weaponId;
    protected boolean isSelected;

    // 강화 수치
    protected double upgradeDamageMultiplier = 1.0;
    protected double upgradeFireRateMultiplier = 1.0;
    protected double upgradeReloadTimeMultiplier = 1.0;
    protected double upgradeBulletMaxSizeAdditive = 0.0;

    // 객체 참조 및 리스트
    protected Player player;
    protected UpgradeManager upgradeManager;
    protected ArrayList<Bullet> bulletList = new ArrayList<>();;
    protected int screenWidth, screenHeight;
    
	Weapon(Player player){
		this.player = player;
	}
	
	// 무기 상태 및 스왑
	public boolean isSelected() {
		return isSelected;
	}
	public void selectedOn() {
		isSelected = true;
	}
	public void selectedOff() {
		isSelected = false;
	}
	public void onWeaponSwap() {
	    this.fireRate = 0.0;
	    this.reloadTimer = 0.0;
	}
	
	// 반환 메서드
	public int getWeaponId() {
		return weaponId;
	}
	public double getDamage() {
		return damage;
	}
	public double getFireCool() {
		return FIRECOOLTIMER;
	}
	public double getBulletMaxSize() {
		return BULLETMAXSIZE;
	}
	public double getReloadTime() {
		return RELOADTIME;
	}
	public ArrayList<Bullet> getBulletList(){
		return bulletList;
	}
	
	// 재장전
	public void onReload() {
		if(reloadTimer <= 0) reloadTimer = RELOADTIME * upgradeReloadTimeMultiplier;
	}
	public void offReload() {
		reloadTimer = 0;
		currentBullet = BULLETMAXSIZE + (int)upgradeBulletMaxSizeAdditive;
	}

	// 발사
	public void fire(double mouseX, double mouseY) {
		if((fireRate <= 0) && (reloadTimer <= 0) && (currentBullet > 0)) {
			fireRate = FIRECOOLTIMER * upgradeFireRateMultiplier;
			currentBullet--;
			addBullet(mouseX, mouseY);
			if(currentBullet <= 0) {
				onReload();
				return;
			}
		}
	}
	public abstract void addBullet(double mouseX, double mouseY);
	
	// 무기 업데이트
	public void update(double deltaTime) {
		if (fireRate > 0) {
	    	if(fireRate - deltaTime > 0) fireRate -= deltaTime;
	    	else fireRate = 0; 
	    }
	    if (reloadTimer > 0) {
	        if (reloadTimer - deltaTime <= 0) offReload();
	        else reloadTimer -= deltaTime;
	    }
	    
	    for(Bullet bullet : bulletList) {
		bullet.update(deltaTime);
	    }
	}

	// 무기 렌더링
	public void draw(Graphics g, Camera camera) {
	    for(Bullet bullet : bulletList) {
	        bullet.draw(g, camera); 
	    }
	}
	
	// 무기 강화 수정
	public void applyUpgrade(Upgrade upgrade) {
		switch (upgrade.getStat()) {
			case DAMAGE:
				upgradeDamageMultiplier = 1.0 + upgrade.calculateApplyValue();
				break;
			case FIRERATE:
				upgradeFireRateMultiplier = 1.0 - upgrade.calculateApplyValue();
				break;
			case BULLETMAXSIZE:
				upgradeBulletMaxSizeAdditive = upgrade.calculateApplyValue(); 
				break;
			case RELOADTIME:
				upgradeReloadTimeMultiplier = 1.0 - upgrade.calculateApplyValue();
				break;
		}
	}
}
