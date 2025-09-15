package br.mackenzie;

import com.badlogic.gdx.graphics.Texture;

public class Drop extends GameObject {
    
    public Drop(Texture texture, float x, float y, float width, float height) {
        super(texture, x, y, width, height);
    }

    @Override
    public void update(float dt) {
        // Lógica de queda da gota
        sprite.translateY(-2f * dt);
    }
}