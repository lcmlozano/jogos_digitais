package br.mackenzie;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class Main implements ApplicationListener {
    Texture bucketTexture;
    Texture backgroundTexture;
    Texture dropTexture;
    Texture specialDropTexture; // NOVIDADE: Textura para a gota especial
    
    SpriteBatch spriteBatch;
    FitViewport viewport;

    Player player;
    Array<GameObject> dropObjects;
    
    Sound dropSound;
    Music music;

    float dropTimer;
    
    // NOVIDADE: Variáveis para Pontuação e Tempo
    private int score;
    private float gameTime;
    
    // NOVIDADE: Elementos de UI
    private Stage uiStage;
    private Label scoreLabel;
    private Label timeLabel;
    private BitmapFont font;

    @Override
    public void create() {
        bucketTexture = new Texture("bucket.png");
        backgroundTexture = new Texture("background.png");
        dropTexture = new Texture("drop.png");
        specialDropTexture = new Texture("gold_drop.png"); // NOVIDADE

        spriteBatch = new SpriteBatch();
        viewport = new FitViewport(8, 5);

        player = new Player(bucketTexture, 3.5f, 0.5f, 1, 1, viewport);
        dropObjects = new Array<>();

        dropSound = Gdx.audio.newSound(Gdx.files.internal("drop.mp3"));
        music = Gdx.audio.newMusic(Gdx.files.internal("music.mp3"));

        music.setLooping(true);
        music.setVolume(.5f);
        music.play();

        // NOVIDADE: Inicialização da UI
        score = 0;
        gameTime = 0;
        uiStage = new Stage();
        font = new BitmapFont();
        Label.LabelStyle style = new Label.LabelStyle(font, Color.WHITE);
        
        scoreLabel = new Label("Score: " + score, style);
        scoreLabel.setPosition(10, 580); // Posição na tela, não no mundo do jogo

        timeLabel = new Label("Time: 0", style);
        timeLabel.setPosition(10, 550);
        
        uiStage.addActor(scoreLabel);
        uiStage.addActor(timeLabel);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        uiStage.getViewport().update(width, height, true);
    }

    @Override
    public void render() {
        float dt = Gdx.graphics.getDeltaTime();

        // NOVIDADE: Atualiza o tempo de jogo
        gameTime += dt;

        updateGameObjects(dt);
        handleCollisions();
        spawnDroplets(dt);

        drawGameObjects();
        drawUI();
    }

    private void updateGameObjects(float dt) {
        player.update(dt);
        
        for (int i = dropObjects.size - 1; i >= 0; i--) {
            GameObject drop = dropObjects.get(i);
            drop.update(dt);
            if (drop.getBounds().y < -drop.getBounds().height) {
                dropObjects.removeIndex(i);
            }
        }
    }

    private void handleCollisions() {
        for (int i = dropObjects.size - 1; i >= 0; i--) {
            GameObject drop = dropObjects.get(i);
            if (player.getBounds().overlaps(drop.getBounds())) {
                dropObjects.removeIndex(i);
                dropSound.play();
                
                // NOVIDADE: Lógica de pontuação com polimorfismo
                if (drop instanceof SpecialDrop) {
                    score += 5; // Gota especial vale mais pontos!
                } else {
                    score += 1;
                }
                scoreLabel.setText("Score: " + score);
            }
        }
    }

    private void spawnDroplets(float dt) {
        dropTimer += dt;
        if (dropTimer > 1f) {
            dropTimer = 0;
            float worldWidth = viewport.getWorldWidth();
            float dropWidth = 1;
            
            // NOVIDADE: Aleatoriedade para criar gotas normais ou especiais
            GameObject newDrop;
            if (MathUtils.random(0, 9) == 0) { // 10% de chance de ser uma gota especial
                newDrop = new SpecialDrop(specialDropTexture, MathUtils.random(0f, worldWidth - dropWidth), viewport.getWorldHeight(), dropWidth, 1);
            } else {
                newDrop = new Drop(dropTexture, MathUtils.random(0f, worldWidth - dropWidth), viewport.getWorldHeight(), dropWidth, 1);
            }
            
            dropObjects.add(newDrop);
        }
    }
    
    private void drawGameObjects() {
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        spriteBatch.setProjectionMatrix(viewport.getCamera().combined);

        spriteBatch.begin();
        spriteBatch.draw(backgroundTexture, 0, 0, viewport.getWorldWidth(), viewport.getWorldHeight());
        player.draw(spriteBatch);

        for (GameObject drop : dropObjects) {
            drop.draw(spriteBatch);
        }

        spriteBatch.end();
    }

    // NOVIDADE: Método para desenhar a UI
    private void drawUI() {
        uiStage.act();
        uiStage.draw();
        timeLabel.setText("Time: " + (int)gameTime);
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        spriteBatch.dispose();
        bucketTexture.dispose();
        backgroundTexture.dispose();
        dropTexture.dispose();
        specialDropTexture.dispose(); // NOVIDADE
        dropSound.dispose();
        music.dispose();
        font.dispose(); // NOVIDADE
        uiStage.dispose(); // NOVIDADE
    }
}