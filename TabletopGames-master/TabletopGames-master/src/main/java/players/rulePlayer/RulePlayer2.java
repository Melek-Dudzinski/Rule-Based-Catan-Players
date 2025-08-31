package players.rulePlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import core.AbstractGameState;
import core.AbstractPlayer;
import core.actions.AbstractAction;
import core.components.BoardNodeWithEdges;
import games.catan.CatanGameState;
import games.catan.CatanParameters;
import games.catan.CatanParameters.Resource;
import games.catan.components.Building;
import games.catan.components.CatanTile;
import players.PlayerParameters;
import players.rulePlayer.RulePlayerHelper.VertexLocation;

//Port and monopoly focused player
//Setup:
//      Check which tile type has the highest total probability
//      Prioritise placing settlements on that tile type (ensuring highest probability)
//      Place one settlement on a port for that tile type or a wild port (ensuring highest probability)
//Main:
//      If possible spots for building settlements, exchange resources for waned resources if possible
//      Build any settlements possible
//      If possible to upgrade to city, exchange resources for wanted resources if possible
//      Build any cities possible
//      If possible to build roads, prioritise building around tiles of monopoly type
//Robber:
//       Place robber on tile with most settlements/cities adjacent to it
//       Ignore tile if own settlements/cities are adjacent to it
//       Steal from player with currently most victory points

//Possible improvements:
//                      Trading with other players
//                      Using development cards
//                      Improve scoring for best actions


public class RulePlayer2 extends AbstractPlayer{
    Set<String> foundResources = new HashSet<>();
    int PlayerID;
    List<RulePlayerHelper.VertexLocation> ownedVertexs = new ArrayList<>();
    List<RulePlayerHelper.EdgeLocation> ownedEdges = new ArrayList<>();
    Map<VertexLocation, String> harbourLocations = new HashMap<>();
    boolean hasHarbour = false;
    String tileMonopoly = null;
    Resource resourceMonopoly = null;
    

    public RulePlayer2(PlayerParameters params) {
        super(params, "Rule Player2");
    }

    @Override
    public AbstractAction _getAction(AbstractGameState gameState, List<AbstractAction> possibleActions) {
        CatanGameState cgs = (CatanGameState) gameState;
        PlayerID = cgs.getCurrentPlayer();
        String gamePhase = cgs.getGamePhase().toString();
        int randomAction = rnd.nextInt(possibleActions.size());
        harbourLocations = RulePlayerHelper.getHarbourLocations(cgs);

        switch (gamePhase) {
            case "Setup":
                tileMonopoly = RulePlayerHelper.getResourceMonopoly(cgs);
                resourceMonopoly = ((CatanParameters)gameState.getGameParameters()).productMapping.get(CatanTile.TileType.valueOf(tileMonopoly));
                // System.out.println("Resource Monopoly: " + tileMonopoly);
                List<RulePlayerHelper.VertexLocation> bestVertex = RulePlayerHelper.bestSetup(cgs);

                // AbstractAction setupAction = RulePlayerHelper.findActionForVertex(cgs, bestVertex, possibleActions, tileMonopoly, 3, ownedVertexs, ownedEdges);
                //     if (setupAction != null) {
                //         return setupAction;
                //     }

                for (RulePlayerHelper.VertexLocation vertex : bestVertex) {
                    for (AbstractAction action : possibleActions) {
                        if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                            List<CatanTile> neighboringTiles = RulePlayerHelper.getNeighbouringCatanTiles(cgs, vertex.row, vertex.col, vertex.vertex);

                            int count = 0;
                            for (CatanTile tile : neighboringTiles) {
                                if (tile.getTileType().toString().equals(tileMonopoly)) {
                                    count++;
                                }
                            }

                            if (count == 3) {
                                ownedVertexs.add(vertex);
                                RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                ownedEdges.add(edgeLocation);
                                // System.out.println("action 3 " + action.toString());
                                return action;
                            }
                        }
                    }
                }

                if (!hasHarbour) {

                    // setupAction = RulePlayerHelper.findActionForVertex(cgs, bestVertex, possibleActions, tileMonopoly, 2, ownedVertexs, ownedEdges);
                    // if (setupAction != null) {
                    //     hasHarbour = true;
                    //     return setupAction;
                    // }

                    for (RulePlayerHelper.VertexLocation vertex : bestVertex) {
                        for (AbstractAction action : possibleActions) {
                            if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                                for (Map.Entry<VertexLocation, String> entry: harbourLocations.entrySet()) {
                                    RulePlayerHelper.VertexLocation harbourVertex = entry.getKey();
                                    String harbourResource = entry.getValue();
                                    if (vertex.row == harbourVertex.row && vertex.col == harbourVertex.col && vertex.vertex == harbourVertex.vertex && (harbourResource.equals(resourceMonopoly.toString()) || harbourResource.equals("WILD"))) {
                                        List<CatanTile> neighboringTiles = RulePlayerHelper.getNeighbouringCatanTiles(cgs, vertex.row, vertex.col, vertex.vertex);

                                        int count = 0;
                                        for (CatanTile tile : neighboringTiles) {
                                            if (tile.getTileType().toString().equals(tileMonopoly)) {
                                                count++;
                                            }
                                        }

                                        if (count >= 2) {
                                            hasHarbour = true;
                                            ownedVertexs.add(vertex);
                                            RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                            ownedEdges.add(edgeLocation);
                                            // System.out.println("action 2 " + action.toString());
                                            return action;
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // setupAction = RulePlayerHelper.findActionForVertex(cgs, bestVertex, possibleActions, tileMonopoly, 1, ownedVertexs, ownedEdges);
                    // if (setupAction != null) {
                    //     hasHarbour = true;
                    //     return setupAction;
                    // }

                    for (RulePlayerHelper.VertexLocation vertex : bestVertex) {
                        for (AbstractAction action : possibleActions) {
                            if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                                for (Map.Entry<VertexLocation, String> entry: harbourLocations.entrySet()) {
                                    RulePlayerHelper.VertexLocation harbourVertex = entry.getKey();
                                    String harbourResource = entry.getValue();
                                    if (vertex.row == harbourVertex.row && vertex.col == harbourVertex.col && vertex.vertex == harbourVertex.vertex && (harbourResource.equals(resourceMonopoly.toString()) || harbourResource.equals("WILD"))) {
                                        List<CatanTile> neighboringTiles = RulePlayerHelper.getNeighbouringCatanTiles(cgs, vertex.row, vertex.col, vertex.vertex);

                                        int count = 0;
                                        for (CatanTile tile : neighboringTiles) {
                                            if (tile.getTileType().toString().equals(tileMonopoly)) {
                                                count++;
                                            }
                                        }

                                        if (count == 1) {
                                            hasHarbour = true;
                                            ownedVertexs.add(vertex);
                                            RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                            ownedEdges.add(edgeLocation);
                                            // System.out.println("action 1 " + action.toString());
                                            return action;
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // setupAction = RulePlayerHelper.findActionForVertex(cgs, bestVertex, possibleActions, tileMonopoly, 0, ownedVertexs, ownedEdges);
                    // if (setupAction != null) {
                    //     hasHarbour = true;
                    //     return setupAction;
                    // }

                    for (RulePlayerHelper.VertexLocation vertex : bestVertex) {
                        for (AbstractAction action : possibleActions) {
                            if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                                for (Map.Entry<VertexLocation, String> entry: harbourLocations.entrySet()) {
                                    RulePlayerHelper.VertexLocation harbourVertex = entry.getKey();
                                    String harbourResource = entry.getValue();
                                    if (vertex.row == harbourVertex.row && vertex.col == harbourVertex.col && vertex.vertex == harbourVertex.vertex && (harbourResource.equals(resourceMonopoly.toString()) || harbourResource.equals("WILD"))) {
                                        hasHarbour = true;
                                        ownedVertexs.add(vertex);
                                        RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                        ownedEdges.add(edgeLocation);
                                        // System.out.println("action 0 " + action.toString());
                                        return action;
                                    }
                                }
                            }
                        }
                    }
                }

                // setupAction = RulePlayerHelper.findActionForVertex(cgs, bestVertex, possibleActions, tileMonopoly, 3, ownedVertexs, ownedEdges);
                // if (setupAction != null) {
                //     return setupAction;
                // }

                for (RulePlayerHelper.VertexLocation vertex : bestVertex) {
                    for (AbstractAction action : possibleActions) {
                        if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                            List<CatanTile> neighboringTiles = RulePlayerHelper.getNeighbouringCatanTiles(cgs, vertex.row, vertex.col, vertex.vertex);

                            int count = 0;
                            for (CatanTile tile : neighboringTiles) {
                                if (tile.getTileType().toString().equals(tileMonopoly)) {
                                    count++;
                                }
                            }

                            if (count == 3) {
                                ownedVertexs.add(vertex);
                                RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                ownedEdges.add(edgeLocation);
                                // System.out.println("action 3 " + action.toString());
                                return action;
                            }
                        }
                    }
                }

                // setupAction = RulePlayerHelper.findActionForVertex(cgs, bestVertex, possibleActions, tileMonopoly, 2, ownedVertexs, ownedEdges);
                // if (setupAction != null) {
                //     return setupAction;
                // }

                for (RulePlayerHelper.VertexLocation vertex : bestVertex) {
                    for (AbstractAction action : possibleActions) {
                        if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                            List<CatanTile> neighboringTiles = RulePlayerHelper.getNeighbouringCatanTiles(cgs, vertex.row, vertex.col, vertex.vertex);

                            int count = 0;
                            for (CatanTile tile : neighboringTiles) {
                                if (tile.getTileType().toString().equals(tileMonopoly)) {
                                    count++;
                                }
                            }

                            if (count == 2) {
                                ownedVertexs.add(vertex);
                                RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                ownedEdges.add(edgeLocation);
                                // System.out.println("action 2 " + action.toString());
                                return action;
                            }
                        }
                    }
                }

                // setupAction = RulePlayerHelper.findActionForVertex(cgs, bestVertex, possibleActions, tileMonopoly, 1, ownedVertexs, ownedEdges);
                // if (setupAction != null) {
                //     return setupAction;
                // }

                for (RulePlayerHelper.VertexLocation vertex : bestVertex) {
                    for (AbstractAction action : possibleActions) {
                        if (action.toString().contains("(x=" + vertex.row + " y=" + vertex.col + " vertex=" + vertex.vertex + ")")) {
                            List<CatanTile> neighboringTiles = RulePlayerHelper.getNeighbouringCatanTiles(cgs, vertex.row, vertex.col, vertex.vertex);

                            int count = 0;
                            for (CatanTile tile : neighboringTiles) {
                                if (tile.getTileType().toString().equals(tileMonopoly)) {
                                    count++;
                                }
                            }

                            if (count == 1) {
                                ownedVertexs.add(vertex);
                                RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                ownedEdges.add(edgeLocation);
                                // System.out.println("action 1 " + action.toString());
                                return action;
                            }
                        }
                    }
                }
            case "Main":
                List<AbstractAction> possibleBuyCity = new ArrayList<>();
                List<AbstractAction> possibleBuySettlement = new ArrayList<>();
                List<AbstractAction> possibleBuyRoad = new ArrayList<>();
                List<AbstractAction> possibleBuyDevelopmentCard = new ArrayList<>();
                List<AbstractAction> possibleTrade = new ArrayList<>();
                List<AbstractAction> possibleExchange = new ArrayList<>();
                for (AbstractAction action : possibleActions) {
                    if (action.toString().contains("Buy:City")) {
                        possibleBuyCity.add(action);
                    }
                    if (action.toString().contains("Buy:Settlement")) {
                        possibleBuySettlement.add(action);
                    }
                    if (action.toString().contains("Buy:Road")) {
                        possibleBuyRoad.add(action);
                    }
                    if (action.toString().contains("Buy:DevelopmentCard")) {
                        possibleBuyDevelopmentCard.add(action);
                    }
                    if (action.toString().contains("Trade")) {
                        possibleTrade.add(action);
                    }
                    if (action.toString().contains("exchanges")) {
                        possibleExchange.add(action);
                    }
                }

                // System.out.println(possibleExchange);

                List<BoardNodeWithEdges> buildableSpots = new ArrayList<>();
                for (BoardNodeWithEdges node : cgs.getGraph().getBoardNodes()) {
                    if (RulePlayerHelper.canBuildSettlement(node, PlayerID)) {
                        buildableSpots.add(node);
                    }
                }
                if (buildableSpots.size() > 0 && possibleBuySettlement.size() == 0) {
                    if (possibleExchange.size() > 0) {
                        for (AbstractAction action : possibleExchange) {
                            if ((cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.LUMBER).getValue() == 4 && action.toString().contains("exchanges 4 LUMBER")) || (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.BRICK).getValue() == 4 && action.toString().contains("exchanges 4 BRICK")) || (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.GRAIN).getValue() == 4 && action.toString().contains("exchanges 4 GRAIN")) || (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.WOOL).getValue() == 4 && action.toString().contains("exchanges 4 WOOL"))) {
                                break;
                            }
                            if (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.LUMBER).getValue() == 0 && action.toString().contains("for 1 LUMBER")) {
                                // System.out.println("Lumber: " + cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.LUMBER).getValue() + " Action: " + action.toString());
                                return action;
                            } else if (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.BRICK).getValue() == 0 && action.toString().contains("for 1 BRICK")) {
                                // System.out.println("Brick: " + cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.BRICK).getValue() + " Action: " + action.toString());
                                return action;
                            } else if (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.GRAIN).getValue() == 0 && action.toString().contains("for 1 GRAIN")) {
                                // System.out.println("Grain: " + cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.GRAIN).getValue() + " Action: " + action.toString());
                                return action;
                            } else if (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.WOOL).getValue() == 0 && action.toString().contains("for 1 WOOL")) {
                                // System.out.println("Wool: " + cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.WOOL).getValue() + " Action: " + action.toString());
                                return action;
                            }
                        }
                    } else {
                        return possibleActions.get(possibleActions.size() - 1); // End turn action
                    }
                }

                if (possibleBuySettlement.size() > 0) {
                    AbstractAction action = possibleBuySettlement.get(rnd.nextInt(possibleBuySettlement.size()));
                    RulePlayerHelper.VertexLocation vertexLocation = RulePlayerHelper.ActionParser.extractVertex(action.toString(), cgs);
                    List<CatanTile> neighboringTiles = new ArrayList<>();
                    int[][] coords = RulePlayerHelper.getNeighbouringTiles(vertexLocation.row, vertexLocation.col, vertexLocation.vertex);
                        for (int[] coord : coords) {
                            int c = coord[0], r = coord[1];
                            CatanTile tile = cgs.getBoard()[c][r];
                            if (tile != null) {
                                neighboringTiles.add(tile);
                            }
                        }
                        Set<String> thisVertexResources = new HashSet<>();
                        for (CatanTile tile : neighboringTiles) {
                            thisVertexResources.add(tile.getTileType().toString());
                        }
                    for (CatanTile tile : neighboringTiles) {
                        if (!foundResources.contains(tile.getTileType().toString())) {
                            foundResources.add(tile.getTileType().toString());
                        }
                    }
                    ownedVertexs.add(new RulePlayerHelper.VertexLocation(vertexLocation.row, vertexLocation.col, vertexLocation.vertex, RulePlayerHelper.getVertexScore(cgs.getBoard(), vertexLocation.row, vertexLocation.col, vertexLocation.vertex)));
                    return action;
                }

                List<BoardNodeWithEdges> upgradableSettlements = new ArrayList<>();
                for (BoardNodeWithEdges node : cgs.getGraph().getBoardNodes()) {
                    if (RulePlayerHelper.canUpgradeToCity(node, PlayerID)) {
                        upgradableSettlements.add(node);
                    }
                }
                if (upgradableSettlements.size() > 0) {
                    if (possibleExchange.size() > 0) {
                        for (AbstractAction action : possibleExchange) {
                            if ((cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.ORE).getValue() <= 6 && action.toString().contains("exchanges 4 ORE")) || (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.GRAIN).getValue() <= 5 && action.toString().contains("exchanges 4 GRAIN")) ) {
                                continue;
                            }
                            if (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.ORE).getValue() == 2 && action.toString().contains("for 1 ORE")) {
                                // System.out.println("ORE: " + cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.ORE).getValue() + " Action: " + action.toString());
                                return action;
                            } else if (cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.GRAIN).getValue() == 1 && action.toString().contains("for 1 GRAIN")) {
                                // System.out.println("GRAIN: " + cgs.getPlayerResources(PlayerID).get(CatanParameters.Resource.GRAIN).getValue() + " Action: " + action.toString());
                                return action;
                            }
                        }
                    }
                }
                if (possibleBuyCity.size() > 0) {
                    AbstractAction bestAction = possibleBuyCity.get(0);
                    int highScore = 0;
                    int score = 0;
                    for (AbstractAction action : possibleBuyCity) {
                        RulePlayerHelper.VertexLocation vertexLocation = RulePlayerHelper.ActionParser.extractVertex(action.toString(), cgs);
                        score = RulePlayerHelper.getVertexScore(cgs.getBoard(), vertexLocation.row, vertexLocation.col, vertexLocation.vertex);
                        if (score > highScore) {
                            highScore = score;
                            bestAction = action;
                        }
                    }
                    // System.out.println("Best City: " + bestaction.toString() + " Score: " + highScore);
                    if (bestAction == null) {
                        return possibleActions.get(rnd.nextInt(possibleActions.size()));
                    } else {
                        return bestAction;
                    }
                }

                if (possibleBuyRoad.size() > 0) {
                    return getBestRoadAction(possibleBuyRoad, cgs);
                }
                return possibleActions.get(possibleActions.size() - 1); // End turn action
            case "Robber":
                return RulePlayerHelper.bestRobberAction(possibleActions, cgs);
            case "End":
                return possibleActions.get(randomAction);
            default:
                return possibleActions.get(randomAction);
        }
    }

    @Override
    public AbstractPlayer copy() {
        throw new UnsupportedOperationException("Unimplemented method 'copy'");
    }

    public AbstractAction getBestRoadAction(List<AbstractAction> possibleActions, CatanGameState gameState) {
        AbstractAction bestAction = null;
        int bestScore = -1;
        for (AbstractAction action : possibleActions) {
            RulePlayerHelper.EdgeLocation edgeLocation = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
            List<RulePlayerHelper.VertexLocation> edgeVertices = RulePlayerHelper.getVerticesOnEdge(gameState, edgeLocation);

            for (RulePlayerHelper.VertexLocation vertex : edgeVertices) {
                if (RulePlayerHelper.isVertexBuildable(gameState, vertex)) {
                    int score = 0;
                    List<CatanTile> neighbouringTiles = RulePlayerHelper.getNeighbouringCatanTiles(gameState, vertex.row, vertex.col, vertex.vertex);
                    for (CatanTile tile : neighbouringTiles) {
                        if (tile.getTileType().toString().equals(tileMonopoly)) {
                            score++;
                            score += RulePlayerHelper.diceProbabilities.getOrDefault(tile.getNumber(), 0);
                        }
                    }
                    if (score > bestScore) {
                        bestScore = score;
                        bestAction = action;
                    }
                }
            }
        }
        if (bestAction == null) {
            return possibleActions.get(rnd.nextInt(possibleActions.size()));
        } else {
            return bestAction;
        }
    }
}
