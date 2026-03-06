package Object;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import Core.Camera;

public class HealPack {
	private double worldX, worldY;
	private double healValue;
	private int hitBoxWidth, hitBoxHeight, screenWidth, screenHeight;
	private BufferedImage image;
	
	public HealPack(double worldX, double worldY, int screenWidth, int screenHeight) {
		this.worldX = worldX;
		this.worldY = worldY;
		hitBoxWidth = 30;
		hitBoxHeight = 30;
		healValue = 30;
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		
		// 이미지
		try {
			image = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/HealPack.png"));
			image = image.getSubimage(172, 224, 683, 584);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
	}
	
	// 반환 메서드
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
	public double getHeal() {
		return healValue;
	}
	
	// 힐팩 렌더링
	public void draw(Graphics g, Camera camera){
        int screenX = (int)(worldX - camera.getWorldX());
        int screenY = (int)(worldY - camera.getWorldY());

        if (screenX + hitBoxWidth > 0 && screenX < screenWidth && 
                screenY + hitBoxHeight > 0 && screenY < screenHeight) {
                g.drawImage(image, screenX, screenY, hitBoxWidth, hitBoxHeight, null);
        }
	}
}
