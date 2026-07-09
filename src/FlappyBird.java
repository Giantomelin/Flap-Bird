import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList; 
import java.util.Random;    
import javax.swing.*;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    int LarguraBorda = 360;
    int AlturaBorda = 640;
    
    // imagens
    Image birdImage;
    Image backgroundImage;
    Image bottomPipeImage;
    Image topPipeImage;

    // bird
    int birdX = LarguraBorda / 8;
    int birdY = AlturaBorda / 2;
    int birdwidth = 34;
    int birdheight = 24;

    class Bird {
        int x = birdX;
        int y = birdY;
        int width = birdwidth;
        int height = birdheight;
        Image img;
        
        Bird(Image img){
            this.img = img;
        }
    }
    
    // pipes(canos)
    int pipeX = LarguraBorda;
    int pipeY = 0;
    int pipeWidth = 64;
    int pipeHeight = 512;

    class Pipe { 
        int x = pipeX;
        int y = pipeY;
        int width = pipeWidth;
        int height = pipeHeight;
        Image img;
        boolean passed = false; 
        
        Pipe(Image img){
            this.img = img;
        }
    }
    
    // logica do jogo
    Bird bird;
    int velocityX = -4;
    int velocityY = 0;
    int gravity = 1;

    ArrayList<Pipe> pipes; 
    Random random = new Random();

    boolean GameOver = false;
    double counter = 0;

    Timer gameLoop;
    Timer placePipesTimer;

    FlappyBird(){
        setPreferredSize(new Dimension(LarguraBorda, AlturaBorda));
        
        // Ativa o foco do teclado nesta tela
        setFocusable(true);
        addKeyListener(this);
        
        backgroundImage = new ImageIcon(getClass().getResource("./flappybirdbg.png")).getImage();
        birdImage = new ImageIcon(getClass().getResource("./flappybird.png")).getImage();
        topPipeImage = new ImageIcon(getClass().getResource("./toppipe.png")).getImage();
        bottomPipeImage = new ImageIcon(getClass().getResource("./bottompipe.png")).getImage();
       
        bird = new Bird(birdImage);
        pipes = new ArrayList<>();
        
        // Corrigido: "Timer" com T maiúsculo
        placePipesTimer = new Timer(1500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                placePipes();
            }
        });
        placePipesTimer.start(); // Corrigido o ponto "." e o nome
    
        gameLoop = new Timer(1000 / 60, this);
        gameLoop.start(); // Corrigido: adicionado o ";" no final
    } // Fechamento correto do construtor FlappyBird()
        
    public void paintComponent (Graphics g){
        super.paintComponent(g);
        draw(g);
    }
    
    public void draw(Graphics g){
        g.drawImage(backgroundImage, 0, 0, LarguraBorda, AlturaBorda, null);
        g.drawImage(bird.img, bird.x, bird.y, bird.width, bird.height, null);
        
        for (int i = 0; i < pipes.size(); i++) {
            Pipe pipe = pipes.get(i);
            g.drawImage(pipe.img, pipe.x, pipe.y, pipe.width, pipe.height, null);
        }
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("" + (int)counter, 10, 20);
    }
    
    public void placePipes(){
        // Lógica inicial para criar o cano superior
        int randomPipeY = (int) (pipeY - pipeHeight/4 - Math.random() * pipeHeight/2); // Gera uma posição Y aleatória para o cano superior
        int openingSpace = AlturaBorda / 4; // Espaço entre os canos

        Pipe topPipe = new Pipe(topPipeImage);
        topPipe.y = randomPipeY;
        pipes.add(topPipe);
        Pipe bottomPipe = new Pipe(bottomPipeImage);
        bottomPipe.y = topPipe.y + pipeHeight + openingSpace; // Posiciona o cano inferior abaixo do cano superior
        pipes.add(bottomPipe);
    }   
    
    public void move(){
        velocityY += gravity;
        bird.y += velocityY;
        bird.y = Math.max(bird.y, 0);
        
        
        for (int i = 0; i < pipes.size(); i++) {
           
            Pipe pipe = pipes.get(i);
            pipe.x += velocityX;

             if (!pipe.passed && bird.x > pipe.x + pipe.width) {
                pipe.passed = true;
                counter += 0.5; // Incrementa o contador para cada par de canos passados
            }
           
            if (Colission(bird, pipe)) {
                GameOver = true;
            }
             // Remove os canos que saíram da tela 
        }
        if (bird.y > AlturaBorda) {
            GameOver = true;
        }
    }

    public boolean Colission(Bird a, Pipe b){
        return a.x < b.x + b.width &&
                a.x + a.width > b.x &&
                a.y < b.y + b.height &&
                a.y + a.height > b.y;

    }
    
    @Override
    public void actionPerformed (ActionEvent e) {
        move();
        repaint();
        if (GameOver) {
            placePipesTimer.stop();
            gameLoop.stop();
        }
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            velocityY = -9; // Ajustado para -9 (um pulo melhor para gravidade 1)
        }
        if (GameOver) {
           bird.y = birdY; // Reseta a posição do pássaro
           bird.x = birdX; // Reseta a posição do pássaro
           pipes.clear(); // Limpa os canos existentes
              counter = 0; // Reseta o contador
              GameOver = false; // Reseta o estado de Game Over
                placePipesTimer.start(); // Reinicia o timer de colocação de canos
                gameLoop.start(); // Reinicia o loop do jogo 
        }
    }

    // Funções obrigatórias da interface KeyListener que precisam existir
    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {}
}