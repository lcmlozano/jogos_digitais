package br.mackenzie;

import com.badlogic.gdx.graphics.Texture;

public class SpecialDrop extends Drop {
    
    public SpecialDrop(Texture texture, float x, float y, float width, float height) {
        super(texture, x, y, width, height);
    }

    @Override
    public void update(float dt) {
        // Gota especial cai mais rápido (o dobro da velocidade)
        sprite.translateY(-4f * dt);
    }
}