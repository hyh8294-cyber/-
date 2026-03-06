package weapon;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Core.Camera;
import Core.GameManager;
import entity.Enemy;
import entity.Player;
import system.QuadeTree;

public class Spirit {
	// 모드 정의
    public enum mode { ATTACK, DEFENSE, RECALL }

    // 스피릿 기본 상태
    private double worldX, worldY;
    private double speed, damage;
    private int hitBoxWidth = 30, hitBoxHeight = 30;
    private BufferedImage image;

    // 공격 모드
    private mode spiritMode = mode.ATTACK;
    private boolean targetOn = false;
    private Enemy targetEnemy;

    // 방어 모드
    private double orbitRadius = 200.0;
    private double orbitAngle = 0.0;
    private double orbitSpeed = 4.0;

    // 참조
    private Player player;
    private QuadeTree quadTree;
    private Camera camera;
    private ArrayList<Enemy> chaseEnemyList = new ArrayList<>();
    private int screenWidth, screenHeight;
    
    // 이동
    private double directionX, directionY;
    
	public Spirit(Player player, int screenWidth, int screenHeight, double speed, QuadeTree quadtree, Camera camera) {
		// 기본 상태 초기화
		this.player = player;
        this.worldX = player.getWorldX();
        this.worldY = player.getWorldY();
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.speed = speed;
        this.damage = 50;
        this.quadTree = quadtree;
        this.camera = camera;
        targetOn = false;
		spiritMode = mode.ATTACK;
		
		// 이미지
		try {
			image  = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/bird1.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
	}

	// 스피릿 업데이트
	public void update(double deltaTime, GameManager gameManager) {
		if(player.getCurrentHp() <= 30 && spiritMode == mode.ATTACK) spiritMode = mode.RECALL;
		else if(player.getCurrentHp() > 30 && spiritMode == mode.DEFENSE) spiritMode = mode.ATTACK;
        	
		if(spiritMode == mode.ATTACK) {
			if(!isTargetOn()) {
				chaseEnemyList.clear();
				quadTree.spiritSearchEnemy(chaseEnemyList, camera.getWorldX(), camera.getWorldY(), (double)screenWidth, (double)screenHeight);
				if(gameManager.isBossAlive()) {
					chaseEnemyList.add(gameManager.getEnemyBoss());
				}
				searchTarget(chaseEnemyList);
			}
			if(targetEnemy != null && targetOn) {
				getDirection();
				move(deltaTime);
			}
			else{
				targetOff();
			}
		}
		else if(spiritMode == mode.DEFENSE) {
			orbitAngle += orbitSpeed * deltaTime;
			if (orbitAngle > 2 * Math.PI) orbitAngle -= 2 * Math.PI;
			double targetOrbitX = player.getWorldX() + orbitRadius * Math.cos(orbitAngle);
			double targetOrbitY = player.getWorldY() + orbitRadius * Math.sin(orbitAngle);
			worldX = targetOrbitX;
            worldY = targetOrbitY;
		}
		else if(spiritMode == mode.RECALL) {
			getDirection();
			move(deltaTime);
		}
	}
	
	// 이동
	public void getDirection() {
		double deltaX, deltaY, distance;
		
		if(spiritMode == mode.ATTACK) {
			deltaX = targetEnemy.getWorldX() - worldX;
			deltaY = targetEnemy.getWorldY() - worldY;
			distance = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
			if(distance > 0.01) {
				directionX = deltaX / distance;
				directionY = deltaY / distance;
			}
			else {
				directionX = 0.0;
				directionY = 0.0;
			}
		}
		else if(spiritMode == mode.DEFENSE) {
			double targetOrbitX = player.getWorldX() + orbitRadius * Math.cos(orbitAngle);
			double targetOrbitY = player.getWorldY() + orbitRadius * Math.sin(orbitAngle);
			deltaX = targetOrbitX - worldX;
			deltaY = targetOrbitY - worldY;
			distance = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
			if (distance > 0.01) {
				directionX = deltaX / distance;
				directionY = deltaY / distance;
			} 
			else {
				directionX = 0.0;
				directionY = 0.0;
			}
		}
		else if(spiritMode == mode.RECALL){
			deltaX = player.getWorldX() - worldX;
			deltaY = player.getWorldY() - worldY;
			distance = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
			if(distance > 0.01) {
				directionX = deltaX / distance;
				directionY = deltaY / distance;
			}
			else {
				directionX = 0.0;
				directionY = 0.0;
			}
		}
	}
	public void move(double deltaTime) {
		worldX += directionX * speed * deltaTime;
		worldY += directionY * speed * deltaTime;
	}
	
	// 반환 메서드
	public String getSpiritMode() {
		return spiritMode.toString();
	}
	public boolean isTargetOn() {
		return targetOn;
	}
	public double getWorldX() {
		return worldX;
	}
	public double getWorldY() {
		return worldY;
	}
	public int getHitBoxWidth() {
		return hitBoxWidth;
	}
	public int getHitBoxHeight() {
		return hitBoxHeight;
	}
	public double getDamage() {
		return damage;
	}
	public Enemy getTarget() {
		return targetEnemy;
	}
	
	// 리콜 모드 종료
	public void recallOff(GameManager gameManager) {
		chaseEnemyList.clear();
		if(player.getCurrentHp() <= 30) {
			spiritMode = mode.DEFENSE;
		}
		else {
			spiritMode = mode.ATTACK;
			quadTree.enemySearchTarget(chaseEnemyList, camera.getWorldX(), camera.getWorldY(), (double)screenWidth, (double)screenHeight);
			if(gameManager.isBossAlive()) {
				chaseEnemyList.add(gameManager.getEnemyBoss());
			}
			if(chaseEnemyList.isEmpty()) {
				targetOff();
			}
			else {
				searchTarget(chaseEnemyList);
				targetOn = true;
			}
		}
	}

	// 적 탐색
	public void searchTarget(ArrayList<Enemy> enemyList) {
		this.targetEnemy = null;
		this.targetOn = false;
		if (enemyList.isEmpty()) {
		return;
		}
		double deltaX, deltaY, distance, currentTargetDistance = 10000;
		for(Enemy enemy : enemyList) {
			if (enemy.getCurrentHp() <= 0) {
	             continue; 
	        }
			deltaX = enemy.getWorldX() - worldX;
			deltaY = enemy.getWorldY() - worldY;
			distance = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
			if(distance < currentTargetDistance) {
				currentTargetDistance = distance;
				targetEnemy = enemy;
			}
		}
		if(targetEnemy != null) {
			targetOn = true;
		}
	}
	
	// 타겟 삭제
	public void targetOff() {
		targetOn = false;
		targetEnemy = null;
		spiritMode = mode.RECALL;
		chaseEnemyList.clear();
	}
	
	// 모드 변환
	public void chageMode(mode mode) {
		spiritMode = mode;
	}
	
	// 스피릿 렌더링
	public void draw(Graphics g, Camera camera) {
	    int screenX = (int)(worldX - camera.getWorldX());
	    int screenY = (int)(worldY - camera.getWorldY());
	    g.setColor(Color.WHITE);
	    if (screenX + hitBoxWidth > 0 && screenX < screenWidth && 
	            screenY + hitBoxHeight > 0 && screenY < screenHeight) {
	    	g.drawImage(image, screenX, screenY , hitBoxWidth, hitBoxHeight, null);
	    }
	}

}