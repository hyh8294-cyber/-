package system;

import java.util.Random;

import Core.Camera;
import Core.GameTimer;
import entity.Enemy;
import entity.EnemyBoss;
import entity.EnemyElite;
import entity.Player;

public class SpawnManager {
	// 몹 스탯
	private int enemySpeed;
	private double enemyHp, enemyDamage;
	private double enemyWorldX, enemyWorldY;
	
	// 스폰 관리자 시스템
	private Random random;
	private int mapEnd = 100 * 32;
	private int screenWidth, screenHeight;
	private Camera camera;
	
	private double difficultyMult;
	
	public SpawnManager(int screenWidth, int screenHeight, Camera camera){
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		this.camera = camera;
		random = new Random();
	}
	
	// 스폰 관리자 업데이트
	public void update(GameTimer timer) {
		double playTime = timer.getTotalTime();
		difficultyMult = 1.0 + (playTime / 60.0) * 0.1;
	}
	
	// 일반 몹 생성
	public Enemy getEnemy(Player player) {
		enemyHp = 100.0 * difficultyMult;
		enemySpeed = 50;
		enemyDamage = 10.0 * difficultyMult;
		
		double cameraLeft = camera.getWorldX();
		double cameraRight = camera.getWorldX() + screenWidth;
		double cameraTop = camera.getWorldY();
		double cameraBottom = camera.getWorldY() + screenHeight;
		int area = random.nextInt(4);
		double randomX = (double)random.nextInt(mapEnd);

		double randomY = (double)random.nextInt(mapEnd);
	    
		if(randomX < cameraLeft) {
			enemyWorldX = randomX;
		}
		else {
			enemyWorldX = cameraRight + randomX - cameraLeft;

		}
		if(randomX < cameraTop) {
			enemyWorldY = randomY;
		}
		else {
			enemyWorldY = cameraBottom + randomY - cameraTop;
		}
		enemyWorldX = Math.max(0, Math.min(mapEnd, enemyWorldX));
		enemyWorldY = Math.max(0, Math.min(mapEnd, enemyWorldY));

		return new Enemy(player, enemySpeed, enemyHp, enemyDamage, enemyWorldX, enemyWorldY, screenWidth, screenHeight);
	}
	
	// 엘리트 몹 생성
	public EnemyElite getEnemyElite(Player player) {
		enemyHp = 100.0 * 3 * difficultyMult;
		enemySpeed = 50 * 2;
		enemyDamage = (10.0 + 20) * difficultyMult;
		
		double cameraLeft = camera.getWorldX();
		double cameraRight = camera.getWorldX() + screenWidth;
		double cameraTop = camera.getWorldY();
		double cameraBottom = camera.getWorldY() + screenHeight;
		int area = random.nextInt(4);
		double randomX = (double)random.nextInt(mapEnd);

		double randomY = (double)random.nextInt(mapEnd);
	    
		if(randomX < cameraLeft) {
			enemyWorldX = randomX;
		}
		else {
			enemyWorldX = cameraRight + randomX - cameraLeft;

		}
		if(randomX < cameraTop) {
			enemyWorldY = randomY;
		}
		else {
			enemyWorldY = cameraBottom + randomY - cameraTop;
		}
		enemyWorldX = Math.max(0, Math.min(mapEnd, enemyWorldX));
		enemyWorldY = Math.max(0, Math.min(mapEnd, enemyWorldY));
		return new EnemyElite(player, enemySpeed, enemyHp, enemyDamage, enemyWorldX, enemyWorldY, screenWidth, screenHeight);
	}
	
	// 보스 몹 생성
	public EnemyBoss getEnemyBoss(Player player) {
		enemyHp = 100.0 * 100;
		enemySpeed = 50 * 2;
		enemyDamage = 50;
		
		double cameraLeft = camera.getWorldX();
		double cameraRight = camera.getWorldX() + screenWidth;
		double cameraTop = camera.getWorldY();
		double cameraBottom = camera.getWorldY() + screenHeight;
		int area = random.nextInt(4);
		double randomX = (double)random.nextInt(mapEnd);

		double randomY = (double)random.nextInt(mapEnd);
	    
		if(randomX < cameraLeft) {
			enemyWorldX = randomX;
		}
		else {
			enemyWorldX = cameraRight + randomX - cameraLeft;

		}
		if(randomX < cameraTop) {
			enemyWorldY = randomY;
		}
		else {
			enemyWorldY = cameraBottom + randomY - cameraTop;
		}
		enemyWorldX = Math.max(0, Math.min(mapEnd, enemyWorldX));
		enemyWorldY = Math.max(0, Math.min(mapEnd, enemyWorldY));
		return new EnemyBoss(player, enemySpeed, enemyHp, enemyDamage, enemyWorldX, enemyWorldY, screenWidth, screenHeight);
	}
}
