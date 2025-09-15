package br.mackenzie;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

//Esta classe representa o balde. Ela herda de GameObject e implementa a lógica de movimento do jogador, lendo as entradas do teclado ou toque.
public class Player extends GameObject {

    private Vector2 touchPos;
    private Viewport viewport;
    
    public Player(Texture texture, float x, float y, float width, float height, Viewport viewport) {
        super(texture, x, y, width, height);
        this.viewport = viewport;
        this.touchPos = new Vector2();
    }

    @Override
    public void update(float dt) {
        float speed = 4f;
        float worldWidth = viewport.getWorldWidth();
        float bucketWidth = sprite.getWidth();

        // Movimento via teclado
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            sprite.translateX(speed * dt);
        } else if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            sprite.translateX(-speed * dt);
        }
        
        // Movimento via toque ou mouse
        if (Gdx.input.isTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY());
            viewport.unproject(touchPos);
            sprite.setCenterX(touchPos.x);
        }

        // Garante que o jogador não saia da tela
        sprite.setX(MathUtils.clamp(sprite.getX(), 0, worldWidth - bucketWidth));
    }
}