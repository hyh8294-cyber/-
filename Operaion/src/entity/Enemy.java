package entity;

import java.awt.Graphics;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import Core.Camera;
import view.GameFrame;

public class Enemy extends Entity{
	
	// 몹 데미지
	protected double damage;
	
	// 화면 크기
	protected int screenWidth, screenHeight;
	
	// 몹 이동 
	protected double directionX, directionY;
	protected Player player;
	protected double playerX, playerY;
	
	public Enemy(Player player, double speed, double maxHp, double damage, double worldX, double worldY, int screenWidth, int screenHeight){
		super();
		// 에네미 초기화
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		this.currentHp = maxHp;
		this.maxHp = maxHp;
		this.damage = damage;
		this.worldX = worldX;
		this.worldY = worldY;
		this.player = player;
		this.speed = speed;
		hitBoxWidth = 32;
		hitBoxHeight = 32;
		try {
			image = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/enemy.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
	}
	
	// 몹 업데이트 
	public void update(double deltaTime) {
		getDirection();
		move(directionX, directionY, speed, deltaTime);
	}
	
	// 적대 객체와 충돌
	public boolean takeDamage(double damage){
		if(isAlive && currentHp - damage > 0) {
			currentHp -= damage;
			return isAlive;
		}
		else {
			currentHp = 0;
			isAlive = false;
			return isAlive;
		}
	}
	
	// 이동
	public void getDirection() {
		double deltaX = player.getWorldX() - worldX;
		double deltaY = player.getWorldY() - worldY;
		double distance = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
		// 부동 소수점 때문에
		if(distance > 0.01) {
			directionX = deltaX / distance;
			directionY = deltaY / distance;
		}
		else {
			directionX = 0.0;
			directionY = 0.0;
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
    
    // 반환 메서드
	public double getCurrentHp() {
		return currentHp;
	}
	public double getDamage() {
		return this.damage;
	}

    // 몹 렌더링
    public void draw(Graphics g, Camera camera) {
        int screenX = (int)(worldX - camera.getWorldX());
        int screenY = (int)(worldY - camera.getWorldY());

        if (screenX + hitBoxWidth > 0 && screenX < screenWidth && 
                screenY + hitBoxHeight > 0 && screenY < screenHeight) {
                g.drawImage(image, screenX, screenY, hitBoxWidth, hitBoxHeight, null);
        }

    }
}

