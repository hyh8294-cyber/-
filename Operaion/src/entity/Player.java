	package entity;
	import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import javax.imageio.ImageIO;

import Core.Camera;
import Core.GameManager;
import system.QuadeTree;
import system.Upgrade;
import system.UpgradeManager;
import weapon.Riple;
import weapon.Shotgun;
import weapon.Weapon;
	
	public class Player extends Entity { 
		// 키 관련 내부 클래스
		public class KeyPressing {
			private int keyCode;
			private boolean isPressed;
			public KeyPressing(int keyCode, boolean isPressed) {
		        this.keyCode = keyCode;
		        this.isPressed = isPressed;
		    }
		}
		//시스템 및 매니저
	    private UpgradeManager upgradeManager;
	    private GameManager gameManager;
	    private ArrayList<KeyPressing> keyPressingList;

	    // 이동 및 상태 변수(무적, 저주)
	    private int keyX, keyY;
	    private double dashCool, dashCoolMax = 5.0, dashDuration, dashDurationMax = 0.3, dashSpeed = 600.0;
	    private double invulnTimer, invulnDuration = 1.0;
	    private boolean speedCurse = false, directionCurse = false;
	    private double bossCurseSpeedMultiplier = 1.0;

	    // 이미지
	    private BufferedImage playerImagesheet, playerImage;
	    private final int PLAYER_IMAGE_WIDTH = 16, PLAYER_IMAGE_HEIGHT = 32;
	    private int walk1 = 1, walk2 = 97;
	    private int walkCounter = 0, walkChange = 0;

	    // 전투 및 성장
	    private ArrayList<Weapon> weaponList = new ArrayList<>();
	    private ArrayList<Enemy> enemyList = new ArrayList<>();
	    private Enemy targetEnemy;
	    private boolean autoFire = true;
	    private double maxExp = 20, currentExp = 0;
	    private int currentLevel = 1, Expcount = 0;
	    private double baseMaxHp;

	    // 강화 수치
	    private double upgradeHpAdditive = 0.0;
	    private double upgradeSpeedMultiplier = 1.0;
	    private double upgradeDashCoolMaxMultiplier = 1.0;
	    private double upgradeDashSpeedMultiplier = 1.0;
	    private double upgradeInvulnDurationMultiplier = 1.0;
	    private double upgradeExpValueMultiplier = 1.0;
	    
	    // 화면 크기
	    private int screenWidth, screenHeight;
	    public Player(double MaxHp, double Speed, int screenWidth, int screenHeight, UpgradeManager upgradeManager, GameManager gameManager) {
	        super();
	        // 게임 상태 초기화
	        this.screenWidth = screenWidth;
	        this.screenHeight = screenHeight;
	        this.gameManager = gameManager;
	        this.upgradeManager = upgradeManager;
	        
	        // 플레이어 스탯 초기화
	        this.baseMaxHp = MaxHp;
	        this.maxHp = baseMaxHp;
	        this.currentHp = maxHp;
	        this.speed = Speed;
	        this.hitBoxWidth = 32;
	        this.hitBoxHeight = 32;
	        this.worldX = (mapEnd / 2.0) - (hitBoxWidth / 2.0);
	        this.worldY = (mapEnd / 2.0) - (hitBoxHeight / 2.0);
	        
	        // 이미지
	        try {
	            playerImagesheet = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/rogue.png"));
	            playerImage = playerImagesheet.getSubimage(1, 0, PLAYER_IMAGE_WIDTH, PLAYER_IMAGE_HEIGHT);
	        } catch (IOException e) {
	            e.printStackTrace();
	            System.err.println("이미지 파일을 로드할 수 없습니다.");
	        }
	        
	        // 입력 키 초기화
	        keyPressingList = new ArrayList<>();
	        keyPressingList.add(new KeyPressing(KeyEvent.VK_W, false));
	        keyPressingList.add(new KeyPressing(KeyEvent.VK_S, false));
	        keyPressingList.add(new KeyPressing(KeyEvent.VK_A, false));
	        keyPressingList.add(new KeyPressing(KeyEvent.VK_D, false));
	        
	        // 무기 초기화
	        weaponList.add(new Riple(this, screenWidth, screenHeight, upgradeManager));
	        weaponList.add(new Shotgun(this, screenWidth, screenHeight, upgradeManager));

	    }
	    
	    // 플레이어 업데이트
		public void update(double deltaTime, QuadeTree quadeTree, double mouseX, double mouseY) {
			if(isAlive) {
				if(dashCool > 0) {
					if(dashCool - deltaTime < 0) dashCool = 0;
					else dashCool -= deltaTime;
				}
				if(invulnTimer > 0) {
					if(invulnTimer - deltaTime < 0) invulnTimer = 0;
					else invulnTimer -= deltaTime;
				}
				if(dashDuration > 0) {
					if(dashDuration - deltaTime < 0) dashDuration = 0;
					else dashDuration -= deltaTime;
				}
				keyDirection();
				if(dashDuration > 0) {
					move(keyX, keyY, dashSpeed * upgradeDashSpeedMultiplier * bossCurseSpeedMultiplier, deltaTime);
					playerImage = playerImagesheet.getSubimage(66, 144, PLAYER_IMAGE_WIDTH, PLAYER_IMAGE_HEIGHT);
				}
				else {
					move(keyX, keyY, speed * upgradeSpeedMultiplier * bossCurseSpeedMultiplier, deltaTime);
					if(keyX != 0 || keyY != 0) {
						walkMotion();
					}
					else{
						playerImage = playerImagesheet.getSubimage(1, 0, PLAYER_IMAGE_WIDTH, PLAYER_IMAGE_HEIGHT);
						walkCounter = 0; 
						walkChange = 0;
					}
				}
				if(isAutoFire()) {
					getTargetEnemy(quadeTree);
					if(targetEnemy != null) {
						selectedWeaponFire(targetEnemy.getWorldX(), targetEnemy.getWorldY());
					}
				}
				else {
					selectedWeaponFire(mouseX, mouseY);
				}

			}
			for(Weapon weapon : weaponList) {
				weapon.update(deltaTime);
			}
		}
		
		// 플레이어 렌더팅
	    public void draw(Graphics g, Camera camera) {
	    	int screenX = (int)(worldX - camera.getWorldX());
	        int screenY = (int)(worldY - camera.getWorldY()) - 32;
	    	g.drawImage(playerImage, screenX, screenY , PLAYER_IMAGE_WIDTH*2, PLAYER_IMAGE_HEIGHT*2, null);
	    	for(Weapon weapon : weaponList) {
	            weapon.draw(g, camera);
	        }
	    }
	    
	    // 반환 메서드
		public double getSpeed() {
			return speed;
		}
		public String getStringHp() {
			return (String)((int)currentHp + " / " + maxHp);
		}
		public double getCurrentExp() {
			return currentExp;
		}
		public double getMaxExp() {
			return maxExp;
		}
		public double getCurrentHp() {
			return currentHp;
		}
		public double getMaxHp() {
			return maxHp;
		}
		public double getDashSpeed() {
			return dashSpeed;
		}
		public double getDashCoolMax() {
			return dashCoolMax;
		}
		public double getinvulnDuration() {
			return invulnDuration;
		}
		public int getExpCount() {
			return Expcount;
		}
		public int getLevel() {
			return currentLevel;
		}
		public double getInvulnTimer() {
		    return invulnTimer;
		}
	    public ArrayList<Weapon> getWeaponList() {
	    	return weaponList;
	    }
		
		// 플레이어 저주
		public boolean isCurse() {
			return speedCurse;
		}
		public void curseSpeed() {
			Random random = new Random();
			bossCurseSpeedMultiplier = (random.nextDouble() * 5) + 1.0;
			speedCurse = true;
		}
		public void recoverSpeed() {
			bossCurseSpeedMultiplier = 1.0;
			speedCurse = false;
		}
		public void curseDirection() {
			directionCurse = true;
		}
		public void recoverDirection() {
			directionCurse = false;
		}
		public boolean isDirectionCurse() {
			return directionCurse;
		}
		
		// 대시
		public void dash() {
			if(dashCool > 0 || dashDuration > 0) {
				return;
			}
			keyDirection();
			if(keyX == 0 && keyY == 0) {
				return;
			}
			dashCool = dashCoolMax * upgradeDashCoolMaxMultiplier;
		    invulnTimer = invulnDuration * upgradeInvulnDurationMultiplier;
		    dashDuration = dashDurationMax;
		}
		
		// 적대 객체 충돌 처리
		public boolean takeDamage(double damage){
			if(invulnTimer > 0) {
				return isAlive;
			}
			if((isAlive) && (currentHp - damage > 0)) {
				currentHp -= damage;
				invulnTimer = invulnDuration * upgradeInvulnDurationMultiplier;
				return isAlive;
			}
			else {
				currentHp = 0;
				isAlive = false;
				return isAlive;
			}
		}
		
		// 경험치 구슬 충돌 처리
		public void takeExp(double exp) {
			Expcount++;
			currentExp += exp * (1.0 * upgradeExpValueMultiplier);
			while(currentExp >= maxExp) {
				gameManager.PlayerLevelUp();
				currentExp -= maxExp;
				maxExp *= 1.5; 
			}
		}
		
		// 힐팩 충돌 처리
		public void Healing(double value) {
			currentHp += value;
			if(currentHp > maxHp) currentHp = maxHp;
		}
		
		// 레벨업
		public void levelUp() {
			currentLevel++;
		}
		
		// 증강 수치 수정
		public void applyUpgrade(Upgrade upgrade) {
			switch (upgrade.getStat()) {
				case MAXHP:
					upgradeHpAdditive = upgrade.calculateApplyValue();
					maxHp = baseMaxHp + upgradeHpAdditive;
					break;
				case SPEED:
					upgradeSpeedMultiplier = 1.0 + upgrade.calculateApplyValue();
					break;
				case DASHCOOLMAX:
					this.upgradeDashCoolMaxMultiplier = 1.0 - upgrade.calculateApplyValue(); 
					break;
				case EXPVALUE:
					this.upgradeExpValueMultiplier = upgrade.calculateApplyValue();
					break;
				case DASH_SPEED:
					this.upgradeDashSpeedMultiplier = 1.0 + upgrade.calculateApplyValue(); 
					break;
				case INVULNDURATION:
					this.upgradeInvulnDurationMultiplier = 1.0 + upgrade.calculateApplyValue();
					break;
			}
		}
		
		//발사
		public void selectedWeaponFire(double targetX, double targetY) {
			for(Weapon weapon : weaponList) {
		        if(weapon.isSelected()) { 
		            weapon.fire(targetX, targetY);
		        }
		    }
		}
		public void switchWeapon(int weaponId) {
			for(Weapon weapon : weaponList) {
				if(weapon.getWeaponId() == weaponId) weapon.selectedOn();
				else weapon.selectedOff();
			}
		}
		public void getTargetEnemy(QuadeTree quadeTree) {
			double distance, distanceTarget = -1, searchRange = 100;
			enemyList.clear();
			targetEnemy = null;
			quadeTree.enemySearchTarget(enemyList, worldX - searchRange, worldY - searchRange, searchRange * 2, searchRange * 2);
			for(Enemy enemy : enemyList) {
				distance = playerToEnemy(enemy);
				if(distanceTarget == -1 || distance < distanceTarget) {
					distanceTarget = distance;
					targetEnemy = enemy;
				}
			}
		}
		public double playerToEnemy(Enemy enemy) {
			return Math.sqrt(Math.pow(worldX - enemy.getWorldX(), 2) + Math.pow(worldY - enemy.getWorldY(), 2));
		}
		public void changeAutoFire() {
			if(autoFire) autoFire = false;
			else autoFire = true;
		}
		public boolean isAutoFire() {
			return autoFire;
		}
		
		// 이동
		public void setKeyStatus(int keyCode, boolean state) {
			for (KeyPressing keyPressing : keyPressingList) {
		        if (keyPressing.keyCode == keyCode) {
		        	keyPressing.isPressed = state;
		        }
			}
		}
		public void keyDirection() {
			keyX = 0;
			keyY = 0;
		    for (KeyPressing keyState : keyPressingList) {
		        if (keyState.isPressed) {
		            if (keyState.keyCode == KeyEvent.VK_W) {
		            	if(!directionCurse) keyY = -1;
		            	else keyY = 1;
		            }
		            else if (keyState.keyCode == KeyEvent.VK_S) {
		            	if(!directionCurse) keyY = 1;
		            	else keyY = -1;
		            }
		            else if (keyState.keyCode == KeyEvent.VK_A) {
		            	if(!directionCurse)keyX = -1;
		            	else keyX = 1;
		            }
		            else if (keyState.keyCode == KeyEvent.VK_D) {
		            	if(!directionCurse) keyX = 1;
		            	else keyX = -1;
		            }
		        }
		    }
		}
		public void move(double directionX, double directionY, double speed, double deltaTime) {
		    worldX += directionX * speed * deltaTime;
		    worldY += directionY * speed * deltaTime;

		    if(worldX < 0) worldX = 0;
		    else if (worldX > mapEnd - hitBoxWidth) worldX = mapEnd - hitBoxWidth; 
		    if(worldY < 0) worldY = 0;
		    else if (worldY > mapEnd - hitBoxHeight) worldY = mapEnd - hitBoxHeight;
		}
		public void walkMotion() {
	    	walkChange++;
	    	
	    	if(walkChange >= 10) {
	    		
	    		if(walkCounter == 0) {
	    			walkCounter = 1;
	                playerImage = playerImagesheet.getSubimage(walk2, 0, PLAYER_IMAGE_WIDTH, PLAYER_IMAGE_HEIGHT);
	    		} else {
	    			walkCounter = 0;
	                playerImage = playerImagesheet.getSubimage(walk1, 0, PLAYER_IMAGE_WIDTH, PLAYER_IMAGE_HEIGHT);
	    		}
	    		
	    		walkChange = 0;
	    	}
	    }
	}