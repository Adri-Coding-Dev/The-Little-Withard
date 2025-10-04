package tile;

import main.GamePanel;
import entity.Player;
import java.awt.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

public class PlainManager {
    GamePanel gp;
    Tile[] tile;
    int mapTileNum[][];
    
    // Lista para almacenar áreas de colisión de árboles
    private List<Rectangle> treeCollisionAreas;

    public PlainManager(GamePanel gp) {
        this.gp = gp;
        tile = new Tile[10];
        mapTileNum = new int[gp.maxWorldCor][gp.maxWorldRow];
        treeCollisionAreas = new ArrayList<>();
        getTileImage();
        loadMap("/maps/prueba.txt");
        initializeCollisionAreas();
    }

    public void loadMap(String mapPath) {
        try {
            InputStream is = getClass().getResourceAsStream(mapPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));

            int col = 0;
            int row = 0;

            while (col < gp.maxWorldCor && row < gp.maxWorldRow) {
                String line = br.readLine();
                while (col < gp.maxWorldCor) {
                    String numbers[] = line.split(" ");
                    int num = Integer.parseInt(numbers[col]);
                    mapTileNum[col][row] = num;
                    col++;
                }
                if (col == gp.maxWorldCor) {
                    col = 0;
                    row++;
                }
            }
            br.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Inicializar áreas de colisión basadas en el mapa
    private void initializeCollisionAreas() {
        treeCollisionAreas.clear();
        
        for (int worldRow = 0; worldRow < gp.maxWorldRow; worldRow++) {
            for (int worldCol = 0; worldCol < gp.maxWorldCor; worldCol++) {
                int tileNum = mapTileNum[worldCol][worldRow];
                
                if (tileNum == 2) { // tree1.png
                    // Coordenadas del mundo donde se coloca el árbol
                    int worldX = worldCol * 46;
                    int worldY = worldRow * 36;
                    
                    // Área de colisión del árbol (solo el tronco, no todo el sprite)
                    // El árbol se dibuja en: screenX-19, screenY-100 con tamaño 104x133
                    // Pero la colisión debe ser solo con el tronco
                    int treeCollisionX = worldX - 19 + 35;  // Ajuste para el tronco
                    int treeCollisionY = worldY - 100 + 80; // Ajuste para el tronco
                    int treeCollisionWidth = 30;  // Ancho del tronco
                    int treeCollisionHeight = 40; // Alto del tronco
                    
                    treeCollisionAreas.add(new Rectangle(
                        treeCollisionX, treeCollisionY, 
                        treeCollisionWidth, treeCollisionHeight
                    ));
                }
            }
        }
    }

    /**
	 * ===============================================================================
	 *                                     COLISION
	 * ===============================================================================
	 */
    public void checkCollision() {
        gp.player.collisionOn = false;
        
        //-->Area completa del jugador (coordenadas)
        Rectangle playerArea = new Rectangle(
            gp.player.worldX + gp.player.solidArea.x,
            gp.player.worldY + gp.player.solidArea.y,
            gp.player.solidArea.width,
            gp.player.solidArea.height
        );
        
        //--> Bucle que recorra todos los arbloes verficando la colision
        for (Rectangle treeArea : treeCollisionAreas) {
            if (playerArea.intersects(treeArea)) {
                gp.player.collisionOn = true;
                
                //--> Informacion de las coordenadas del arbol detectado
//                System.out.println("¡Colisión con árbol detectada!");
//                System.out.println("Jugador - X: " + gp.player.worldX + " Y: " + gp.player.worldY);
//                System.out.println("Árbol: " + treeArea);
                
                return;
            }
        }
    }

    public void getTileImage() {
        try {
            tile[0] = new Tile();
            tile[0].image = ImageIO.read(getClass().getResourceAsStream("/tiles/futbol_grass/1-1.png"));

            tile[1] = new Tile();
            tile[1].image = ImageIO.read(getClass().getResourceAsStream("/tiles/futbol_grass/1-2.png"));

            tile[2] = new Tile();
            tile[2].image = ImageIO.read(getClass().getResourceAsStream("/plains/trees/tree1.png"));

            tile[3] = new Tile();
            tile[3].image = ImageIO.read(getClass().getResourceAsStream("/tiles/ceramic/1-4.png"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void drawBeforePlayer(Graphics2D g2) {
        int worldCol = 0;
        int worldRow = 0;

        while (worldCol < gp.maxWorldCor && worldRow < gp.maxWorldRow) {
            int tileNum = mapTileNum[worldCol][worldRow];
            int worldX = worldCol * 46;
            int worldY = worldRow * 36;
            int screenX = worldX - gp.player.worldX + gp.player.screenX;
            int screenY = worldY - gp.player.worldY + gp.player.screenY;

            if (isInScreen(worldX, worldY) && worldY - 90 < gp.player.worldY) {
                if (tileNum == 2) {
                    g2.drawImage(tile[tileNum].image, screenX-19, screenY-100, 104, 133, null);
                    
                }
            }
            worldCol++;

            if (worldCol == gp.maxWorldCor) {
                worldCol = 0;
                worldRow++;
            }
        }
    }

    public void drawAfterPlayer(Graphics2D g2) {
        int worldCol = 0;
        int worldRow = 0;

        while (worldCol < gp.maxWorldCor && worldRow < gp.maxWorldRow) {
            int tileNum = mapTileNum[worldCol][worldRow];
            int worldX = worldCol * 46;
            int worldY = worldRow * 36;
            int screenX = worldX - gp.player.worldX + gp.player.screenX;
            int screenY = worldY - gp.player.worldY + gp.player.screenY;

            if (isInScreen(worldX, worldY) && worldY - 90 > gp.player.worldY) {
                if (tileNum == 2) {
                    g2.drawImage(tile[tileNum].image, screenX-19, screenY-100, 104, 133, null);
                }
            }
            worldCol++;

            if (worldCol == gp.maxWorldCor) {
                worldCol = 0;
                worldRow++;
            }
        }
    }
    
    private boolean isInScreen(int worldX, int worldY) {
        return worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
               worldX - 2*gp.tileSize < gp.player.worldX + gp.player.screenX &&
               worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
               worldY - 2*gp.tileSize < gp.player.worldY + gp.player.screenY;
    }
}