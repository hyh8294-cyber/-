package system;

import Object.Exp;
import Object.HealPack;
import entity.Entity;
import entity.Player;
import weapon.Bullet;
import weapon.Spirit;

public class CollisionManager {
	QuadeTree quadeTree;
	
	public CollisionManager(QuadeTree quadeTree) {
		this.quadeTree = quadeTree;
	}
	
	// 엔티티 서로 겹침 해소
	public void resolveCollision(Entity obj1, Entity obj2) {
	    double dx = obj1.getWorldX() - obj2.getWorldX();
	    double dy = obj1.getWorldY() - obj2.getWorldY();
	    double distance = Math.sqrt(dx * dx + dy * dy);
	    double minSeparation = (obj1.getHitBoxWidth() + obj2.getHitBoxWidth()) / 2.0;
	    
	    double overlap = minSeparation - distance;
	    
	    if (overlap > 0) {
	        final double SEPARATION_BUFFER = 1.0;

	        double pushDistance = overlap / 2.0 + SEPARATION_BUFFER;
	        
	        if (distance > 0.01) {
	            double normX = dx / distance;
	            double normY = dy / distance;

	            obj1.knockback(normX * pushDistance, normY * pushDistance);

	            obj2.knockback(-normX * pushDistance, -normY * pushDistance);
	        }
	    }
	}
	
	// 엔티티 충돌 검사
	public boolean isCollisionsEntity(Entity obj1, Entity obj2) {
		double obj1_left = obj1.getWorldX();
		double obj1_right = obj1.getWorldX() + obj1.getHitBoxWidth();
		double obj1_top = obj1.getWorldY();
		double obj1_bottom = obj1.getWorldY() + obj1.getHitBoxHeight();
		
		double obj2_left = obj2.getWorldX();
		double obj2_right = obj2.getWorldX() + obj2.getHitBoxWidth();
		double obj2_top = obj2.getWorldY();
		double obj2_bottom = obj2.getWorldY() + obj2.getHitBoxHeight();
		
		boolean x_overlap = (obj1_right > obj2_left) && (obj1_left < obj2_right);
	    boolean y_overlap = (obj1_bottom > obj2_top) && (obj1_top < obj2_bottom);

	    return x_overlap && y_overlap;
	}
	
	// 총알, 몹 충돌 검사
    public boolean isCollisionsBullet(Bullet bullet, Entity enemy) {
		double obj1_left = bullet.getWorldX();
		double obj1_right = bullet.getWorldX() + bullet.getHitBoxWidth();
		double obj1_top = bullet.getWorldY();
		double obj1_bottom = bullet.getWorldY() + bullet.getHitBoxHeight();
		
		double obj2_left = enemy.getWorldX();
		double obj2_right = enemy.getWorldX() + enemy.getHitBoxWidth();
		double obj2_top = enemy.getWorldY();
		double obj2_bottom = enemy.getWorldY() + enemy.getHitBoxHeight();
		
		boolean x_overlap = (obj1_right > obj2_left) && (obj1_left < obj2_right);
	    boolean y_overlap = (obj1_bottom > obj2_top) && (obj1_top < obj2_bottom);

	    return x_overlap && y_overlap;
    }
    
    // 경험치, 플레이어 충돌 검사
    public boolean isCollisionsExp(Player player, Exp exp) {
		double obj1_left = player.getWorldX();
		double obj1_right = player.getWorldX() + player.getHitBoxWidth();
		double obj1_top = player.getWorldY();
		double obj1_bottom = player.getWorldY() + player.getHitBoxHeight();
		
		double obj2_left = exp.getWorldX();
		double obj2_right = exp.getWorldX() + exp.getHitBoxWidth();
		double obj2_top = exp.getWorldY();
		double obj2_bottom = exp.getWorldY() + exp.getHitBoxHeight();
		
		boolean x_overlap = (obj1_right > obj2_left) && (obj1_left < obj2_right);
	    boolean y_overlap = (obj1_bottom > obj2_top) && (obj1_top < obj2_bottom);

	    return x_overlap && y_overlap;
    }
    
    // 스피릿, 몹 충돌 검사
    public boolean isCollisionsSpirit(Spirit spirit, Entity entity) {
		double obj1_left = spirit.getWorldX();
		double obj1_right = spirit.getWorldX() + spirit.getHitBoxWidth();
		double obj1_top = spirit.getWorldY();
		double obj1_bottom = spirit.getWorldY() + spirit.getHitBoxHeight();
		
		double obj2_left = entity.getWorldX();
		double obj2_right = entity.getWorldX() + entity.getHitBoxWidth();
		double obj2_top = entity.getWorldY();
		double obj2_bottom = entity.getWorldY() + entity.getHitBoxHeight();
		
		boolean x_overlap = (obj1_right > obj2_left) && (obj1_left < obj2_right);
	    boolean y_overlap = (obj1_bottom > obj2_top) && (obj1_top < obj2_bottom);

	    return x_overlap && y_overlap;
    }
    
    // 힐팩, 플레이어 충돌 검사
    public boolean isCollisionsHealPack(HealPack healPack, Player player) {
		double obj1_left = healPack.getWorldX();
		double obj1_right = healPack.getWorldX() + healPack.getHitBoxWidth();
		double obj1_top = healPack.getWorldY();
		double obj1_bottom = healPack.getWorldY() + healPack.getHitBoxHeight();
		
		double obj2_left = player.getWorldX();
		double obj2_right = player.getWorldX() + player.getHitBoxWidth();
		double obj2_top = player.getWorldY();
		double obj2_bottom = player.getWorldY() + player.getHitBoxHeight();
		
		boolean x_overlap = (obj1_right > obj2_left) && (obj1_left < obj2_right);
	    boolean y_overlap = (obj1_bottom > obj2_top) && (obj1_top < obj2_bottom);

	    return x_overlap && y_overlap;
    }
}
