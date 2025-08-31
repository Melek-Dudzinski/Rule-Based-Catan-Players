package players.rulePlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import core.actions.AbstractAction;
import core.components.BoardNodeWithEdges;
import core.components.Edge;
import games.catan.CatanGameState;
import games.catan.components.Building;
import games.catan.components.CatanTile;

public class RulePlayerHelper {

    // Own tracking for vertex locations
    public static class VertexLocation {
        public final int row, col, vertex, score;

        public VertexLocation(int row, int col, int vertex, int score) {
            this.row = row;
            this.col = col;
            this.vertex = vertex;
            this.score = score;
        }

        @Override
        public String toString() {
            return "VertexLocation(row=" + row + ", col=" + col + ", vertex=" + vertex + ")";
        }
    }

    // Own tracking for edge locations
    public static class EdgeLocation {
        public final int x, y, edge;
    
        public EdgeLocation(int x, int y, int edge) {
            this.x = x;
            this.y = y;
            this.edge = edge;
        }
    
        @Override
        public String toString() {
            return "EdgeLocation(x=" + x + ", y=" + y + ", edge=" + edge + ")";
        }
    }

    // Own tracking for robber moves
    public static class RobberMove {
        public final int x, y;
        public final int victimPlayer;
    
        public RobberMove(int x, int y, int victimPlayer) {
            this.x = x;
            this.y = y;
            this.victimPlayer = victimPlayer;
        }
    
        @Override
        public String toString() {
            return "RobberMove(x=" + x + ", y=" + y + ", victimPlayer=p" + victimPlayer + ")";
        }
    }

    // Record for tracking robber candidates
    public static class RobberCandidate {
        public final AbstractAction action;
        public final RobberMove move;
    
        public RobberCandidate(AbstractAction action, RobberMove move) {
            this.action = action;
            this.move = move;
        }
    }

    // Creats edgeLocartions, vertexLocations or robberMoves from action strings
    public class ActionParser {
        
        public static EdgeLocation extractEdge(String action) {
            Pattern pattern = Pattern.compile("x=\\s*(\\d+)\\s*y=\\s*(\\d+)\\s*edge=\\s*(\\d+)");
            Matcher matcher = pattern.matcher(action);
            if (matcher.find()) {
                int x = Integer.parseInt(matcher.group(1));
                int y = Integer.parseInt(matcher.group(2));
                int edge = Integer.parseInt(matcher.group(3));
                return new EdgeLocation(x, y, edge);
            }
            return null;
        }

        public static EdgeLocation extractEdgeFromAction(String action) {
            Pattern vertexPattern = Pattern.compile("x=\\s*(\\d+)\\s*y=\\s*(\\d+)");
            Matcher vertexMatcher = vertexPattern.matcher(action);
        
            Pattern edgePattern = Pattern.compile("edge=\\s*(\\d+)");
            Matcher edgeMatcher = edgePattern.matcher(action);
        
            if (vertexMatcher.find() && edgeMatcher.find()) {
                int x = Integer.parseInt(vertexMatcher.group(1));
                int y = Integer.parseInt(vertexMatcher.group(2));
                int edge = Integer.parseInt(edgeMatcher.group(1));
                return new EdgeLocation(x, y, edge);
            }
        
            return null;
        }
    
        public static VertexLocation extractVertex(String action, CatanGameState gameState) {
            Pattern pattern = Pattern.compile(
                "(?:x=\\s*(\\d+)\\s*y=\\s*(\\d+)|row=\\s*(\\d+)\\s*col=\\s*(\\d+))\\s*vertex=\\s*(\\d+)"
            );
            Matcher matcher = pattern.matcher(action);
        
            if (matcher.find()) {
                int row, col, vertex = Integer.parseInt(matcher.group(5));
        
                if (matcher.group(1) != null && matcher.group(2) != null) {
                    col = Integer.parseInt(matcher.group(1));
                    row = Integer.parseInt(matcher.group(2));
                } else {
                    row = Integer.parseInt(matcher.group(3));
                    col = Integer.parseInt(matcher.group(4));
                }
        
                return new VertexLocation(row, col, vertex, getVertexScore(gameState.getBoard(), row, col, vertex));
            }
        
            return null;
        }

        public static RobberMove extractRobberMove(String action) {
            Pattern pattern = Pattern.compile("robber to \\((\\d+);(\\d+)\\)\\. Steals from p(\\d+)");
            Matcher matcher = pattern.matcher(action);
        
            if (matcher.find()) {
                int x = Integer.parseInt(matcher.group(1));
                int y = Integer.parseInt(matcher.group(2));
                int victimPlayer = Integer.parseInt(matcher.group(3));
                return new RobberMove(x, y, victimPlayer);
            }
        
            return null;
        }
    }

    // Probabilities of dice rolls, used for tile probabilities
    public static final Map<Integer, Integer> diceProbabilities = new HashMap<>();
    static {
        diceProbabilities.put(2, 1);
        diceProbabilities.put(3, 2);
        diceProbabilities.put(4, 3);
        diceProbabilities.put(5, 4);
        diceProbabilities.put(6, 5);
        diceProbabilities.put(8, 5);
        diceProbabilities.put(9, 4);
        diceProbabilities.put(10, 3);
        diceProbabilities.put(11, 2);
        diceProbabilities.put(12, 1);
    }

    // Returns the score of a vertex based on the neighboring tiles' probabilities
    public static int getVertexScore(CatanTile[][] board, int c, int r, int v) {
        int[][] neighbors = getNeighbouringTiles(c, r, v);
        int score = 0;
        for (int[] neighbor : neighbors) {
            int nc = neighbor[0], nr = neighbor[1];
            int number = board[nc][nr].getNumber();
            score += diceProbabilities.getOrDefault(number, 0);
        }
        return score;
    }

    // Returns the neighboring tiles contributing to a vertex
    public static int[][] getNeighbouringTiles(int c, int r, int vertex) {
        switch (vertex) {
            case 4:// Top-left
                if (r % 2 != 0) {
                    return new int[][]{{c, r}, {c - 1, r}, {c - 1, r - 1}};
                } else {
                    return new int[][]{{c, r}, {c - 1, r}, {c, r - 1}};
                }
            case 5:// Top
                if (r % 2 != 0) {
                    return new int[][]{{c, r}, {c - 1, r - 1}, {c, r - 1}};
                } else {
                    return new int[][]{{c, r}, {c, r - 1}, {c + 1, r - 1}};
                }
            case 0:// Top-right
                if (r % 2 != 0) {
                    return new int[][]{{c, r}, {c, r - 1}, {c + 1, r}};
                } else {
                    return new int[][]{{c, r}, {c + 1, r - 1}, {c + 1, r}};
                }
            case 3:// Bottom-left
                if (r % 2 != 0) {
                    return new int[][]{{c, r}, {c - 1, r}, {c - 1, r + 1}};
                } else {
                    return new int[][]{{c, r}, {c - 1, r}, {c, r + 1}};
                }
            case 2:// Bottom
                if (r % 2 != 0) {
                    return new int[][]{{c, r}, {c - 1, r + 1}, {c, r + 1}};
                } else {
                    return new int[][]{{c, r}, {c, r + 1}, {c + 1, r + 1}};
                }
            case 1:// Bottom-right
                if (r % 2 != 0) {
                    return new int[][]{{c, r}, {c, r + 1}, {c + 1, r}};
                } else {
                    return new int[][]{{c, r}, {c + 1, r + 1}, {c + 1, r}};
                }
            default:
                return new int[0][0];
        }
    }

    // Checks if a settlement can be built, even if no action available
    public static boolean canBuildSettlement(BoardNodeWithEdges graphVertex, int PlayerID) {
        if (graphVertex.getOwnerId() != -1) {
            return false;
        }
        for (BoardNodeWithEdges neighbor : graphVertex.getNeighbours()) {
            if (neighbor.getOwnerId() != -1) {
                return false;
            }
        }
        for (Edge edge : graphVertex.getEdges()) {
            if (edge.getOwnerId() == PlayerID) {
                return true;
            }
        }

        return false;
    }

    // Checks if a city can be built on a given building, even if no action available
    public static boolean canUpgradeToCity(BoardNodeWithEdges node, int PlayerID) {
        if (!(node instanceof Building building)) {
            return false; // Not a building, so can't upgrade
        }
        if (building.getOwnerId() != PlayerID) {
            return false; // Not owned by the player
        }
        if (building.getBuildingType() != Building.Type.Settlement) {
            return false; // Already a city
        }
        return true;
    }

    // Returns action for the best robber move
    // Based on tile probability, number of buildings, and own building penalty
    // Steal from player with most victory points
    public static AbstractAction bestRobberAction(List<AbstractAction> possibleActions, CatanGameState gameState) {
        AbstractAction bestAction = null;
        Map<String, List<RobberCandidate>> tileActions = new HashMap<>();
        double bestScore = -1;;

        for (AbstractAction currentAction : possibleActions) {
            if (currentAction.toString().contains("p-1")) {
                continue;
            } else {
                RobberMove robberMove = ActionParser.extractRobberMove(currentAction.toString());
                String tileCoords = robberMove.x + "," + robberMove.y;
                tileActions.computeIfAbsent(tileCoords, k -> new ArrayList<>()).add(new RobberCandidate(currentAction, robberMove));
            }
        }

        for (Map.Entry<String, List<RobberCandidate>> entry : tileActions.entrySet()) {
            String[] tileCoords = entry.getKey().split(",");
            int x = Integer.parseInt(tileCoords[0]);
            int y = Integer.parseInt(tileCoords[1]);

            Building[] tileBuildings = gameState.getBuildings(gameState.getBoard()[x][y]);
            int numBuildings = 0;
            int ownBuildingPenalty = 0;
            for (Building building : tileBuildings) {
                if (building.getOwnerId() != -1) {
                    if (building.getOwnerId() == gameState.getCurrentPlayer()) {
                        ownBuildingPenalty += 100;
                    } else {
                        // System.out.println("Type: " + building.copy().getType());
                    //     if (building.getType().equals(Building.Type.City)) {
                    //         numBuildings += 2;
                    //     } else {
                    //         numBuildings += 1;
                    //     }
                        numBuildings += 1;
                    }
                }
            }

            int tileProb = diceProbabilities.getOrDefault(gameState.getBoard()[x][y].getNumber(), 0);
            int score = tileProb * numBuildings - ownBuildingPenalty;

            if (score > bestScore) {
                bestScore = score;
                bestAction = getBestActionByVP(entry.getValue(), gameState);
            }
        }
        return bestAction;
    }

    // Given list of actions with players, returns action with player that has most VP
    public static AbstractAction getBestActionByVP(List<RobberCandidate> candidates, CatanGameState gameState) {
        RobberCandidate best = null;
        int maxVP = -1;

        for (RobberCandidate c : candidates) {
            int vp = gameState.getVictoryPoints()[c.move.victimPlayer];
            if (vp > maxVP) {
                maxVP = vp;
                best = c;
            }
        }
        return best != null ? best.action : null;
    }

    // Returns a sorted list of vertexs based on their vertex score
    public static List<VertexLocation> bestSetup(CatanGameState cgs) {
        CatanTile[][] board = cgs.getBoard();
        List<VertexLocation> vertexList = new ArrayList<>();

        // Iterate through all tiles
        for (int c = 0; c < board.length - 1; c++) {
            for (int r = 0; r < board.length - 1; r++) {
                CatanTile tile = board[c][r];

                // Skip SEA tiles (invalid settlement locations)
                if (tile == null || tile.getTileType().toString().equals("SEA")) {
                    continue;
                }

                // Check all 6 possible vertices for this tile
                for (int vertex = 0; vertex < 6; vertex++) {
                    int score = getVertexScore(board, c, r, vertex);
                    if (score > 0) {
                        VertexLocation v = new VertexLocation(c, r, vertex, score);
                        vertexList.add(v);
                    }
                }
            }
        }
        vertexList.sort((a, b) -> Integer.compare(b.score, a.score)); // Sort from best to worst
        return vertexList;
    }

    // Returns resource type that has the highest probability combined on all tiles
    public static String getResourceMonopoly(CatanGameState gameState) {
        Map<String, Integer> resourceCount = new HashMap<>();
        CatanTile[][] board = gameState.getBoard();
        for (CatanTile[] row : board) {
            for (CatanTile tile : row) {
                if (tile != null && tile.getTileType() != null) {
                    String resource = tile.getTileType().toString();
                    int prob = diceProbabilities.getOrDefault(tile.getNumber(), 0);
                    resourceCount.put(resource, resourceCount.getOrDefault(resource, 0) + prob);
                }
            }
        }
        return resourceCount.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .get().getKey();
    }
    
    // Returns a list of neighboring tiles for a given vertex
    public static List<CatanTile> getNeighbouringCatanTiles(CatanGameState cgs, int row, int col, int vertex) {
        List<CatanTile> neighboringTiles = new ArrayList<>();
        int[][] coords = getNeighbouringTiles(row, col, vertex);
        for (int[] coord : coords) {
            int c = coord[0], r = coord[1];
            CatanTile tile = cgs.getBoard()[c][r];
            if (tile != null) {
                neighboringTiles.add(tile);
            }
        }
        return neighboringTiles;
    }

    // Returns a list of board node IDs for a given tile
    public static Integer[] tileToBoardNode(int col, int row, CatanGameState gameState) {
        Integer[] boardNodeIDs = gameState.getBoard()[col][row].getVerticesBoardNodeIDs();
        return boardNodeIDs;
    }

    // Retuns a map of the vertexLocatoins with harbours and their trading types
    public static Map<VertexLocation, String> getHarbourLocations(CatanGameState gameState) {
        Map<VertexLocation, String> harbours = new HashMap<>();
        CatanTile[][] board = gameState.getBoard();
        for (int c = 0; c < board.length - 1; c++) {
            for (int r = 0; r < board.length - 1; r++) {
                Integer[] boardNodeWithVertex = tileToBoardNode(c, r, gameState);
                for (int i = 0; i < boardNodeWithVertex.length; i++) {
                    if (((Building) gameState.getGraph().getNodeByID(boardNodeWithVertex[i])).getHarbour() != null) {
                        harbours.put((new VertexLocation(c, r, i, getVertexScore(board, c, r, i))), ((Building) gameState.getGraph().getNodeByID(boardNodeWithVertex[i])).getHarbour().toString());
                    }
                }
            }
        }
        return harbours;
    }

    // Returns the two verticies on a given edge location
    public static List<VertexLocation> getVerticesOnEdge(CatanGameState gameState, EdgeLocation edgeLocation) {
        List<VertexLocation> verticies = new ArrayList<>();

        verticies.add(new VertexLocation(edgeLocation.x, edgeLocation.y, edgeLocation.edge, getVertexScore(gameState.getBoard(), edgeLocation.x, edgeLocation.y, edgeLocation.edge)));
        verticies.add(new VertexLocation(edgeLocation.x, edgeLocation.y, (edgeLocation.edge + 1) % 6, getVertexScore(gameState.getBoard(), edgeLocation.x, edgeLocation.y, (edgeLocation.edge + 1) % 6)));
    
        return verticies;
    }

    // Cheks if a settlement can be built on a specific vertex
    public static boolean isVertexBuildable(CatanGameState gameState, VertexLocation vertex) {

        Integer[] boardNodeIDs = tileToBoardNode(vertex.col, vertex.row, gameState);
        for (int i = 0; i < boardNodeIDs.length; i++) {
            // System.out.println(((Building) gameState.getGraph().getNodeByID(boardNodeIDs[i])).getEdges());
            if (((Building) gameState.getGraph().getNodeByID(boardNodeIDs[i])).getOwnerId() != -1) {
                return false;
            }
        }
        return true;
    }

    // Work in progress, not used yet
    public static AbstractAction findActionForVertex(CatanGameState gameState, List<VertexLocation> bestVertex, List<AbstractAction> possibleActions, String tileMonopoly, int neighbourCount, List<VertexLocation> ownedVertexs, List<EdgeLocation> ownedEdges) {
        for (VertexLocation vertex : bestVertex) {
            for (AbstractAction action : possibleActions) {
                if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                    List<CatanTile> neighboringTiles = getNeighbouringCatanTiles(gameState, vertex.row, vertex.col, vertex.vertex);

                    int count = 0;
                    for (CatanTile tile : neighboringTiles) {
                        if (tile.getTileType().toString().equals(tileMonopoly)) {
                            count++;
                        }
                    }

                    if (count == neighbourCount) {
                        ownedVertexs.add(vertex);
                        EdgeLocation edgeLocation = ActionParser.extractEdgeFromAction(action.toString());
                        ownedEdges.add(edgeLocation);
                        // System.out.println("action 1 " + action.toString());
                        return action;
                    }
                }
            }
        }
        return null;
    }
}
