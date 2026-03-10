#define GL_SILENCE_DEPRECATION

#ifdef __APPLE__
#include <GLUT/glut.h>
#else
#include <GL/glut.h>
#endif

#include <stdlib.h>
#include <stdio.h>
#include <time.h>
#include <math.h>

/* As teclas são:
 * setinhas para se movimentar na rua
 * espaço para iniciar
 * R para reiniciar
 */

// Função auxiliar para criar materiais com propriedades de luz
void material(float r, float g, float b, float brilho) {
    GLfloat dif[4] = { r, g, b, 1 }; // Cor difusa (a cor principal)
    GLfloat amb[4] = { r*0.3f, g*0.3f, b*0.3f, 1 }; // Luz ambiente (sombra suave)
    GLfloat spec[4] = { 0.2f, 0.2f, 0.2f, 1 }; // Brilho especular (reflexo)
    GLfloat shin[1] = { brilho }; // Concentração do brilho

    // Aplica as propriedades ao material atual
    glMaterialfv(GL_FRONT, GL_DIFFUSE, dif);
    glMaterialfv(GL_FRONT, GL_AMBIENT, amb);
    glMaterialfv(GL_FRONT, GL_SPECULAR, spec);
    glMaterialfv(GL_FRONT, GL_SHININESS, shin);
}

// Definições rápidas de cores para cada objeto
void matCarro()        { material(0.8f, 0.1f, 0.1f, 50); } // Vermelho
void matCaminhao()     { material(0.2f, 0.2f, 0.8f, 40); } // Azul escuro
void matPredio()       { material(0.3f, 0.3f, 0.3f, 10); } // Cinza
void matRoda()         { material(0.05f, 0.05f, 0.05f, 5); } // Preto/Cinza escuro
void matNPC()          { material(0.85f, 0.7f, 0.5f, 10); } // Cor de pele
void matMotoPlayer()   { material(0.0f, 1.0f, 0.0f, 20); } // Verde (Jogador)
void matMotoNPC()      { material(1.0f, 1.0f, 0.0f, 20); } // Amarelo (Outras motos)

float motoXAtual = 0.0f;    // Posição X real da moto (animação suave)
float motoXDesejado = 0.0f; // Posição X alvo (onde ela deve chegar)
int laneAtual = 1;          // Faixa atual (0=Esquerda, 1=Meio, 2=Direita)

int jogoIniciado = 0; // Flag: 0 = Menu, 1 = Jogando
int gameOver = 0;     // Flag: 0 = Vivo, 1 = Bateu

float velocidade = 0.0f; // Velocidade do movimento do cenário

// Configuração do tráfego (linhas de carros)
const int NUM_LINHAS = 12;
float linhaZ[NUM_LINHAS];      // Posição Z de cada linha de carros
int tipoVeiculo[NUM_LINHAS][3]; // O que tem em cada faixa dessa linha (0=Nada, 1=Carro...)
float distLinhas = 10.0f;      // Distância entre linhas
float zInicioLinhas = -20.0f;  // Onde elas começam a aparecer lá no fundo

// Configuração dos prédios
const int NUM_PREDIOS = 40;
float predioZ[NUM_PREDIOS];
float predioX[NUM_PREDIOS];
float alturaPredio[NUM_PREDIOS];

// Converte o índice da faixa (0, 1, 2) para coordenada X do mundo 3D
float laneToX(int lane) {
    if (lane == 0) return -2.5f;
    if (lane == 2) return 2.5f;
    return 0.0f;
}

// Gera aleatoriamente os carros em uma linha específica
void criaLinha(int idx, int ant) {
    for (int l = 0; l < 3; l++) tipoVeiculo[idx][l] = 0; // Limpa a linha
    if (ant) return; // Se a linha anterior tinha carro, deixa esta vazia (segurança)
    int n = rand() % 3; // Decide padrão de tráfego
    // Lógica para preencher 1 ou 2 faixas, deixando sempre uma livre
    if (n == 1) {
        int l = rand() % 3;
        tipoVeiculo[idx][l] = 1 + rand() % 3; // Gera tipo 1, 2 ou 3
    } else if (n == 2) {
        int l1 = rand() % 3;
        int l2;
        do { l2 = rand() % 3; } while (l1 == l2);
        tipoVeiculo[idx][l1] = 1 + rand() % 3;
        tipoVeiculo[idx][l2] = 1 + rand() % 3;
    }
}

// Reseta ou prepara as linhas no começo do jogo
void inicializaLinhas() {
    int ant = 0;
    for (int i = 0; i < NUM_LINHAS; i++) {
        linhaZ[i] = zInicioLinhas - i * distLinhas;
        criaLinha(i, ant);
        ant = 0;
        // Verifica se gerou algo para avisar a próxima linha
        for (int l = 0; l < 3; l++)
            if (tipoVeiculo[i][l] != 0) ant = 1;
    }
}

// Gera os prédios laterais
void inicializaPredios() {
    float z = -5;
    for (int i = 0; i < NUM_PREDIOS; i++) {
        predioZ[i] = z;
        predioX[i] = (i % 2 == 0 ? -8.0f : 8.0f); // Alterna esquerda/direita
        alturaPredio[i] = 4 + rand() % 6; // Altura aleatória
        z -= 3.0f;
    }
}

// Reinicia todas as variáveis para o estado inicial
void resetJogo() {
    jogoIniciado = 0;
    gameOver = 0;
    velocidade = 0;
    laneAtual = 1;
    motoXDesejado = 0;
    motoXAtual = 0;
    inicializaLinhas();
    inicializaPredios();
}

// Checa colisão "bounding box" (caixa simples)
bool verificaColisao() {
    if (gameOver || !jogoIniciado) return false;

    float zFrentePlayer = -1.2f; // Onde fica o bico da moto do jogador

    for (int i = 0; i < NUM_LINHAS; i++) {
        int tipo = tipoVeiculo[i][laneAtual]; // Vê se tem carro na minha faixa
        if (tipo == 0) continue; // Se vazio, ignora

        float z = linhaZ[i];
        float zFrente, zTras;

        // Define o tamanho da "caixa" de colisão dependendo do veículo
        if (tipo == 1) { // Carro
            zTras = z - 1.75f;
            zFrente = z + 1.75f;
        }
        else if (tipo == 2) { // Caminhão
            zTras = z - 3.0f;
            zFrente = z + 3.0f;
        }
        else { // Moto NPC
            zTras = z - 1.0f;
            zFrente = z + 1.0f;
        }

        // Se a moto do jogador estiver dentro dessa caixa, bate
        if (zFrentePlayer >= zTras && zFrentePlayer <= zFrente)
            return true;
    }
    return false;
}

void desenhaJanelas(float h, float ladoX) {
    glDisable(GL_LIGHTING); // Desliga luz para as janelas brilharem (amarelo)
    glColor3f(1,1,0.8);

    // Loop para desenhar vários quadradinhos
    for (float y = 1.0f; y < h; y += 1.0f)
        for (float z = -1.0f; z <= 1.0f; z += 1.0f) {
            glBegin(GL_QUADS);
            // vertices da janela
            glVertex3f(ladoX, y, z-0.2f);
            glVertex3f(ladoX, y, z+0.2f);
            glVertex3f(ladoX, y-0.4f, z+0.2f);
            glVertex3f(ladoX, y-0.4f, z-0.2f);
            glEnd();
        }

    glEnable(GL_LIGHTING);
}

void desenhaRoda(float x, float y, float z) {
    matRoda();
    glPushMatrix(); // Salva posição atual
    glTranslatef(x, y, z); // Vai para o lugar da roda
    glRotatef(90, 0, 1, 0); // Vira a roda de lado
    glutSolidTorus(0.12, 0.22, 12, 20); // Desenha o pneu (rosquinha)
    glPopMatrix(); // Restaura posição
}

void desenhaCarro() {
    matCarro();
    glPushMatrix();
    glScalef(1.6f,0.5f,3.5f); // Estica um cubo para virar chassi
    glutSolidCube(1);
    glPopMatrix();

    // Desenha teto e rodas
    glPushMatrix();
    glTranslatef(0,0.45f,0.2f);
    glScalef(1.6f,0.6f,1.5f);
    glutSolidCube(1);
    glPopMatrix();

    desenhaRoda(-0.8f,-0.1f,-1.2f);
    desenhaRoda(0.8f,-0.1f,-1.2f);
    desenhaRoda(-0.8f,-0.1f,1.2f);
    desenhaRoda(0.8f,-0.1f,1.2f);
}

void desenhaCaminhao() {
    matCaminhao();
    // Caçamba
    glPushMatrix();
    glTranslatef(0,0.3f,-1.6f);
    glScalef(1.6f,0.9f,1.0f);
    glutSolidCube(1);
    glPopMatrix();

    // Baú
    glPushMatrix();
    glTranslatef(0,0.6f,1.0f);
    glScalef(1.6f,1.5f,4.0f);
    glutSolidCube(1);
    glPopMatrix();

    // 6 Rodas
    desenhaRoda(-0.8f,-0.1f,2.5f);
    desenhaRoda(0.8f,-0.1f,2.5f);
    desenhaRoda(-0.8f,-0.1f,-0.6f);
    desenhaRoda(0.8f,-0.1f,-0.6f);
    desenhaRoda(-0.8f,-0.1f,-1.5f);
    desenhaRoda(0.8f,-0.1f,-1.5f);
}

// Desenha o boneco (cabeça, tronco, membros)
void desenhaPessoaNPC() {
    matNPC();
    // Tronco
    glPushMatrix();
    glTranslatef(0,0.45f,0.2f);
    glScalef(0.35f,0.55f,0.3f);
    glutSolidCube(1);
    glPopMatrix();

    // Cabeça
    glPushMatrix();
    glTranslatef(0,0.9f,0.2f);
    glutSolidSphere(0.25,16,16);
    glPopMatrix();

    // Braços e Pernas
    glPushMatrix();
    glTranslatef(0.25f,0.50f,-0.1f);
    glRotatef(-30,1,0,0);
    glScalef(0.15f,0.15f,0.7f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(-0.25f,0.50f,-0.1f);
    glRotatef(-30,1,0,0);
    glScalef(0.15f,0.15f,0.7f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(0.2f,0,-0.1f);
    glScalef(0.18f,0.6f,0.18f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(-0.2f,0,-0.1f);
    glScalef(0.18f,0.6f,0.18f);
    glutSolidCube(1);
    glPopMatrix();
}

void desenhaGuidonNPC() {
    // Desenha duas barras cruzadas para fazer o guidão
    glPushMatrix();
    glTranslatef(0,0.3f,-0.4f);
    glScalef(0.7f,0.1f,0.1f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(0,0.1f,-0.4f);
    glScalef(0.1f,0.3f,0.1f);
    glutSolidCube(1);
    glPopMatrix();
}

// Monta a Moto NPC completa
void desenhaMotoNPC() {
    matMotoNPC(); // Define cor amarela
    // Chassi
    glPushMatrix();
    glScalef(0.1f,0.35f,1.1f);
    glutSolidCube(1);
    glPopMatrix();

    // Rodas
    desenhaRoda(0,-0.1f,-0.7f);
    desenhaRoda(0,-0.1f,0.7f);

    desenhaPessoaNPC(); // Boneco (fica cor de pele)

    matMotoNPC(); // VOLTA para amarelo para desenhar o guidão
    desenhaGuidonNPC();
}

// Escolhe qual veículo desenhar baseado no ID (1, 2 ou 3)
void desenhaVeiculo(int t, float x, float z) {
    glPushMatrix();
    glTranslatef(x,0.4f,z); // Posiciona o veículo na pista
    if (t == 1) desenhaCarro();
    else if (t == 2) desenhaCaminhao();
    else if (t == 3) desenhaMotoNPC();
    glPopMatrix();
}

void desenhaPredio(float x, float z, float h) {
    glPushMatrix();
    glTranslatef(x, h/2, z);
    glScalef(3.0f, h, 3.0f); // Estica o cubo para virar prédio
    matPredio();
    glutSolidCube(1);
    glPopMatrix();

    // Desenha as janelas acesas
    // Cálculos para saber em qual face desenhar as janelas
    glDisable(GL_LIGHTING);
    glColor3f(1,1,0.8);

    float ladoX = (x < 0 ? x + 1.51f : x - 1.51f);

    for (float y = 1.0f; y < h; y += 1.0f)
        for (float zz = -1.0f; zz <= 1.0f; zz += 1.0f) {

            glBegin(GL_QUADS);
            glVertex3f(ladoX,     y, z + zz - 0.2f);
            glVertex3f(ladoX,     y, z + zz + 0.2f);
            glVertex3f(ladoX, y - 0.4f, z + zz + 0.2f);
            glVertex3f(ladoX, y - 0.4f, z + zz - 0.2f);
            glEnd();
        }

    glEnable(GL_LIGHTING);
}


void desenhaChaoPredios() {
    // Desenha as calçadas laterais escuras
    glDisable(GL_LIGHTING);
    glColor3f(0.15f,0.15f,0.15f);

    glBegin(GL_QUADS);
    glVertex3f(-15,0,-300);
    glVertex3f(-5,0,-300);
    glVertex3f(-5,0,50);
    glVertex3f(-15,0,50);
    glEnd();

    glBegin(GL_QUADS);
    glVertex3f(5,0,-300);
    glVertex3f(15,0,-300);
    glVertex3f(15,0,50);
    glVertex3f(5,0,50);
    glEnd();

    glEnable(GL_LIGHTING);
}

void desenhaPista() {
    // Desenha o asfalto
    glDisable(GL_LIGHTING);
    glColor3f(0.2f,0.2f,0.2f);

    glBegin(GL_QUADS);
    glVertex3f(-5,0,10);
    glVertex3f( 5,0,10);
    glVertex3f( 5,0,-300);
    glVertex3f(-5,0,-300);
    glEnd();

    // Desenha as faixas brancas
    glColor3f(1,1,1);

    for (float z = 10; z > -300; z -= 5) {
        glBegin(GL_QUADS); // Faixa esquerda
        glVertex3f(-1.5,0.01,z);
        glVertex3f(-1.3,0.01,z);
        glVertex3f(-1.3,0.01,z-1);
        glVertex3f(-1.5,0.01,z-1);
        glEnd();

        glBegin(GL_QUADS); // Faixa direita
        glVertex3f(1.3,0.01,z);
        glVertex3f(1.5,0.01,z);
        glVertex3f(1.5,0.01,z-1);
        glVertex3f(1.3,0.01,z-1);
        glEnd();
    }

    glEnable(GL_LIGHTING);
}

// Monta a moto do JOGADOR
void desenhaMoto() {
    matMotoPlayer(); // Verde
    glPushMatrix();
    glTranslatef(motoXAtual,0.3f,0); // Acompanha movimento lateral

    // Chassi
    glPushMatrix();
    glScalef(0.1f,0.35f,1.1f);
    glutSolidCube(1);
    glPopMatrix();

    // Caixa
    glPushMatrix();
    glTranslatef(0,0.5f,0.7f);
    glScalef(0.65f,0.4f,0.6f);
    glutSolidCube(1);
    glPopMatrix();

    // Rodas
    desenhaRoda(0,0,-0.7f);
    desenhaRoda(0,0,0.7f);

    matRoda(); // Cinza para o guidão

    glPushMatrix();
    glTranslatef(0,0.3f,-0.4f);
    glScalef(0.7f,0.1f,0.1f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(0,0.1f,-0.4f);
    glScalef(0.1f,0.3f,0.1f);
    glutSolidCube(1);
    glPopMatrix();

    matNPC(); // Pele para o boneco

    // Desenho do boneco do jogador
    glPushMatrix();
    glTranslatef(0,0.45f,0.2f);
    glScalef(0.35f,0.55f,0.3f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(0,0.9f,0.2f);
    glutSolidSphere(0.25,16,16);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(0.25f,0.50f,-0.1f);
    glRotatef(-30,1,0,0);
    glScalef(0.15f,0.15f,0.7f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(-0.25f,0.50f,-0.1f);
    glRotatef(-30,1,0,0);
    glScalef(0.15f,0.15f,0.7f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(0.2f,0,-0.1f);
    glScalef(0.18f,0.6f,0.18f);
    glutSolidCube(1);
    glPopMatrix();

    glPushMatrix();
    glTranslatef(-0.2f,0,-0.1f);
    glScalef(0.18f,0.6f,0.18f);
    glutSolidCube(1);
    glPopMatrix();

    glPopMatrix();
}

void desenhaTelaInicio() {
    glDisable(GL_LIGHTING);
    glColor3f(1,1,1); // Texto branco sem iluminação
    glRasterPos3f(-1,1,-5); // Posição do texto na tela
    char msg[] = "Pressione ESPACO para iniciar";
    for (int i = 0; msg[i]; i++) glutBitmapCharacter(GLUT_BITMAP_HELVETICA_18, msg[i]);
    glEnable(GL_LIGHTING);
}

// Esta função roda cerca de 60 vezes por segundo (Timer)
void atualizaCena(int v) {
    if (jogoIniciado && !gameOver)
        velocidade = 0.25f; // Velocidade do jogo

    // Suavização do movimento da moto
    motoXAtual += (motoXDesejado - motoXAtual) * 0.15f;

    if (jogoIniciado && !gameOver) {
        // Move os carros (linhas) na direção Z
        for (int i = 0; i < NUM_LINHAS; i++) {
            linhaZ[i] += velocidade;
            // Se a linha passou da tela, joga ela lá para o fundo de novo
            if (linhaZ[i] > 15) {
                int ant = (i == 0 ? NUM_LINHAS-1 : i-1);
                int a = 0;
                // Lógica para evitar colisão na criação
                for (int l = 0; l < 3; l++)
                    if (tipoVeiculo[ant][l]) a = 1;

                linhaZ[i] -= NUM_LINHAS * distLinhas;
                criaLinha(i, a); // Cria novos carros
            }
        }

        // Move os prédios
        for (int i = 0; i < NUM_PREDIOS; i++) {
            predioZ[i] += velocidade;

            if (predioZ[i] > 20) {
                // Se saiu da tela, move para o fundo e muda altura
                int ultimo = 0;
                for (int j = 0; j < NUM_PREDIOS; j++)
                    if (predioZ[j] < predioZ[ultimo]) ultimo = j;

                predioZ[i] = predioZ[ultimo] - 3.0f;
                alturaPredio[i] = 4 + rand() % 6;
            }
        }

        // Checa se bateu a cada frame
        if (verificaColisao()) {
            velocidade = 0;
            gameOver = 1;
        }
    }

    glutPostRedisplay(); // Manda redesenhar a tela
    glutTimerFunc(16, atualizaCena, 0); // Chama esta função de novo em 16ms
}

// Função de desenho principal
void display() {
    glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT); // Limpa tela e profundidade
    glLoadIdentity();


    /* Configura a câmera (Olho, Foco, Topo):
    1. Onde a câmera está (atrás e acima da moto)
    2. Para onde ela olha (para a moto)
    3. Onde fica o "céu" (eixo Y para cima)
    */
    gluLookAt(motoXAtual, 3, 8,
              motoXAtual, 0.5, 0,
              0,1,0);

    // ILUMINAÇÃO (Posicionada como um Sol)
    GLfloat posicaoLuz[] = { 5.0f, 15.0f, 5.0f, 1.0f };
    glLightfv(GL_LIGHT0, GL_POSITION, posicaoLuz);

    // Desenha o cenário e objetos
    desenhaChaoPredios();
    desenhaPista();

    matPredio();
    for (int i = 0; i < NUM_PREDIOS; i++)
        desenhaPredio(predioX[i], predioZ[i], alturaPredio[i]);

    desenhaMoto();

    for (int i = 0; i < NUM_LINHAS; i++)
        for (int l = 0; l < 3; l++)
            if (tipoVeiculo[i][l]) {
                desenhaVeiculo(tipoVeiculo[i][l], laneToX(l), linhaZ[i]);
            }

    if (!jogoIniciado) desenhaTelaInicio();

    glutSwapBuffers(); // Troca os buffers
}

// Ajusta a janela se o usuário redimensionar
void reshape(int w, int h) {
    if (h == 0) h = 1;
    glViewport(0,0,w,h);
    glMatrixMode(GL_PROJECTION);
    glLoadIdentity();
    gluPerspective(50,(float)w/h,0.1,200); // Define a lente da câmera (FOV)
    glMatrixMode(GL_MODELVIEW);
}

// Teclado normal
void keyboard(unsigned char key, int x, int y) {
    if (key == 'r' || key == 'R')
        resetJogo();
    else if (key == ' ' && !jogoIniciado) {
        jogoIniciado = 1;
        velocidade = 0.25f;
    }
}

// Teclas especiais (Setas)
void keyboardSpecial(int key, int x, int y) {
    if (!jogoIniciado || gameOver) return;
    if (key == GLUT_KEY_LEFT && laneAtual > 0) laneAtual--; // Vai pra esquerda
    else if (key == GLUT_KEY_RIGHT && laneAtual < 2) laneAtual++; // Vai pra direita
    motoXDesejado = laneToX(laneAtual); // Define nova posição alvo
}

// Configurações iniciais do OpenGL
void init() {
    glClearColor(0.1,0.1,0.1,1); // Fundo cinza escuro
    glEnable(GL_DEPTH_TEST); // Ativa profundidade (coisas na frente tampam as de trás)
    glEnable(GL_LIGHTING); // Ativa sistema de luz
    glEnable(GL_LIGHT0); // Liga a lâmpada 0
    GLfloat luz[] = {0.8,0.8,0.8,1};
    glLightfv(GL_LIGHT0,GL_DIFFUSE,luz); // Cor da luz
    glEnable(GL_NORMALIZE); // Corrige luz em objetos esticados com glScalef

    inicializaLinhas();
    inicializaPredios();
}

int main(int argc, char** argv) {
    srand(time(NULL)); // Inicializa números aleatórios
    glutInit(&argc, argv);
    glutInitDisplayMode(GLUT_DOUBLE | GLUT_RGB | GLUT_DEPTH);
    glutInitWindowSize(900,700);
    glutCreateWindow("Simulador do Entregador");

    init(); // Configura OpenGL

    // Registra as funções de callback
    glutDisplayFunc(display);
    glutReshapeFunc(reshape);
    glutKeyboardFunc(keyboard);
    glutSpecialFunc(keyboardSpecial);
    glutTimerFunc(16, atualizaCena, 0); // Inicia o loop de tempo

    glutMainLoop(); // Começa o jogo
    return 0;
}
