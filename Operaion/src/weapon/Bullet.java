package weapon;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import Core.Camera;
import view.GameFrame;

public class Bullet {
	private double directionX, directionY;
	private double mouseX, mouseY;
	private double damage, speed;
	private double worldX, worldY;
	private int screenWidth, screenHeight;
	private BufferedImage image, imageSheet;
	private int hitBoxWidth, hitBoxHeight;
	private boolean isAlive;
	private double distance, MAXDISTANCE;
	
	Bullet(double startX, double startY, double mouseX, double mouseY, double damage, double speed, int screenWidth, int screenHeight){
		// 총알 상태 초기화
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		this.damage = damage;
		this.speed = speed;
		worldX = startX;
		worldY = startY;
		hitBoxWidth = 8;
		hitBoxHeight = 4;
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		
		// 방향
		getDirection(startX, startY);
		
		// 이미지
		try {
            image = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/bullet1.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
		
		// 생존
		isAlive = true;
		
		// 총알 거리 초기화
		distance = 0.0;
		MAXDISTANCE = 1000.0;
	}
	
	// 총알 생존
	public void offBullet() {
		isAlive = false;
	}

	// 이동
	public void getDirection(double playerX, double playerY) {
		double deltaX = mouseX - playerX;
		double deltaY = mouseY - playerY;
		double distance = Math.sqrt(Math.pow(deltaX, 2) + Math.pow(deltaY, 2));
		// 부동 소수점 때문에
		if(distance > 0.01) {
			directionX = deltaX / distance;
			directionY = deltaY / distance;
		}
		else {
			directionX = 0.0;
			directionY = 1.0;
		}
	}
	public void move(double deltaTime) {
		double lastWorldX = worldX;
		double lastWorldY = worldY;
		
		worldX += speed * directionX * deltaTime; 
		worldY += speed * directionY * deltaTime;
		distance += speed * deltaTime;
		if(distance > MAXDISTANCE) isAlive = false;
	}

	// 총알 업데이트
	public void update(double deltaTime) {
		move(deltaTime);
	}
	
	// 반환 메서드
	public double getDamage() {
		return damage;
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
	public boolean getIsAlive() {
		return isAlive;
	}
	// 총알 렌더팅
	public void draw(Graphics g, Camera camera) {
	    int screenX = (int)(worldX - camera.getWorldX());
	    int screenY = (int)(worldY - camera.getWorldY());

	    if (screenX + hitBoxWidth > 0 && screenX < screenWidth && 
	            screenY + hitBoxHeight > 0 && screenY < screenHeight) {

	        g.drawImage(image, screenX, screenY, hitBoxWidth, hitBoxHeight, null);
	    }
	}
	
}
