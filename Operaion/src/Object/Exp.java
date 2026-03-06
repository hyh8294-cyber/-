package Object;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import Core.Camera;
import system.Upgrade;
import view.GameFrame;

public class Exp {
	// 위치
    private double worldX, worldY;
    private int screenWidth, screenHeight;
    private double value = 10.0;
    
    // 이미지
    private BufferedImage image, imageSheet;
    private final int expSourceX = 7, expSourceY = 8, expSourceWidth = 100, expSourceHeight = 100;
    private int hitBoxWidth = 16, hitBoxHeight = 16;

    // 업그레이드 수치
    private double upgradeExpValueMultiplier = 1.0;
    private double upgradeExpRadiusAdditive = 0.0;
    
	public Exp(double worldX, double worldY, int screenWidth, int screenHeight) {
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		this.worldX = worldX;
		this.worldY = worldY;
		
		// 이미지
		try {
			imageSheet = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/Exp.png"));
			image = imageSheet.getSubimage(expSourceX, expSourceY, expSourceWidth, expSourceHeight);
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
	public double getValue() {
		return value * upgradeExpValueMultiplier;
	}
	public int getHitBoxWidth() {
		return hitBoxWidth + (int)upgradeExpRadiusAdditive;
	}
	public int getHitBoxHeight() {
		return hitBoxHeight + (int)upgradeExpRadiusAdditive;
	}
	
	// 증강 수치 수정
	public void applyUpgrade(Upgrade upgrade) {
		switch (upgrade.getStat()) {
			case EXPVALUE:
				upgradeExpValueMultiplier = 1.0 + upgrade.calculateApplyValue();
				break;
			case EXPRADIUS:
				upgradeExpRadiusAdditive = upgrade.calculateApplyValue();
				break;
		}
	}
	
	// 경험치 구슬 렌더링
    public void draw(Graphics g, Camera camera) {
        int screenX = (int)(worldX - camera.getWorldX());
        int screenY = (int)(worldY - camera.getWorldY());

        if (screenX + hitBoxWidth > 0 && screenX < screenWidth && screenY + hitBoxHeight > 0 && screenY < screenHeight) {
        	Graphics2D g2d = (Graphics2D) g;
        	Shape originalClip = g2d.getClip();
        	
        	// 원형 클리핑 영역 생성
        	Shape bulletClipShape = new Ellipse2D.Double(screenX, screenY, hitBoxWidth, hitBoxHeight);	
        		
            g2d.setClip(bulletClipShape);
            g.drawImage(image, screenX, screenY, hitBoxWidth, hitBoxHeight, null);
            g2d.setClip(originalClip);
        }
    }
}
