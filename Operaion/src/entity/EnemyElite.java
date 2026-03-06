package entity;

import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

public class EnemyElite extends Enemy{
	
	//엘리트 몹은 일반 몹과 기본 스탯이 다를뿐 하는 일은 같음
	public EnemyElite(Player player, double speed, double maxHp, double damage, double worldX, double worldY, int screenWidth, int screenHeight){
		super(player, speed, maxHp, damage, worldX, worldY, screenWidth, screenHeight);
		try {
			image = ImageIO.read(new File("C:/Users/hyh82/eclipse-workspace/Operaion/src/image/elite.png"));
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("파일을 찾거나 읽을 수 없습니다: ");
        }
		hitBoxWidth = 40;
		hitBoxHeight = 40;
	}
}
