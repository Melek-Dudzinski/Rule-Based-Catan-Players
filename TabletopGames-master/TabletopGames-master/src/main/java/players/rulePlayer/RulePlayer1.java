package players.rulePlayer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import core.AbstractGameState;
import core.AbstractPlayer;
import core.actions.AbstractAction;
import core.components.BoardNodeWithEdges;
import core.components.Edge;
import games.catan.CatanGameState;
import games.catan.CatanParameters;
import games.catan.components.CatanTile;
import players.PlayerParameters;

//Limited implementations:
//                        No using development cards. Able to purchase them but not use them
//                        No action to use wild port (3 : 1)

//Expansion focused player
//Setup:
//     Prioritise Forest and Hills tiles for road building to maxamise expansion rate
//     Select the two verticeis that have the highest score. Score is decided by the probability of the adjacent tiles
//     If best vertex is unavailable, go to next best vertex
//Main:
//     Check if there is a possibility to build a city but lacking resources. If can exchange for resources, do so
//     Upgrade any settlements to cities
//     Check if there is a possibility to build settlements but lacking resources. If can exchange for resources, do so
//     Build settlements if possible
//     If possible, build roads to expand to the best vertexes
//     Prioritise building towards tiles of types not currently owned with highest probability
//Robber:
//       Place robber on tile with most settlements/cities adjacent to it
//       Ignore tile if own settlements/cities are adjacent to it
//       Steal from player with currently most victory points

//Possible improvements:
//                      Trading with other players
//                      Using development cards
//                      Improve scoring for best actions

public class RulePlayer1 extends AbstractPlayer{
    Set<String> foundResources = new HashSet<>();
    int PlayerID;
    List<RulePlayerHelper.VertexLocation> ownedVertexs = new ArrayList<>();
    List<RulePlayerHelper.EdgeLocation> ownedEdges = new ArrayList<>();
    

    public RulePlayer1(PlayerParameters params) {
        super(params, "Rule Player1");
    }

    @Override
    public AbstractAction _getAction(AbstractGameState gameState, List<AbstractAction> possibleActions) {
        CatanGameState cgs = (CatanGameState) gameState;
        PlayerID = cgs.getCurrentPlayer();
        String gamePhase = cgs.getGamePhase().toString();
        int randomAction = rnd.nextInt(possibleActions.size());

        switch (gamePhase) {
            case "Setup":
                List<RulePlayerHelper.VertexLocation> bestVertex = RulePlayerHelper.bestSetup(cgs);
                for (int i = 0; i < bestVertex.size(); i++) {
                    for (AbstractAction action : possibleActions) {
                        if (action.toString().contains("(x=" + bestVertex.get(i).row + " y=" + bestVertex.get(i).col + " vertex=" + bestVertex.get(i).vertex + ")")) {
                            List<CatanTile> neighboringTiles = RulePlayerHelper.getNeighbouringCatanTiles(cgs, bestVertex.get(i).row, bestVertex.get(i).col, bestVertex.get(i).vertex);
                            Set<String> thisVertexResources = new HashSet<>();
                            for (CatanTile tile : neighboringTiles) {
                                thisVertexResources.add(tile.getTileType().toString());
                            }

                            if (foundResources.size() == 0) {
                                if (thisVertexResources.contains("FOREST") || thisVertexResources.contains("HILLS")) {
                                    foundResources.addAll(thisVertexResources);
                                    // System.out.println("Best Vertex: " + bestVertex.get(i).toString() + ", Neighboring Tiles: " + neighboringTiles.toString());
                                    ownedVertexs.add(bestVertex.get(i));
                                    RulePlayerHelper.EdgeLocation edgeLoc = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                    ownedEdges.add(edgeLoc);
                                    return action;
                                } else {
                                    continue;
                                }
                            }

                            if (foundResources.contains("FOREST") && foundResources.contains("HILLS")) {
                                // System.out.println("Best Vertex: " + bestVertex.get(i).toString() + ", Neighboring Tiles: " + neighboringTiles.toString());
                                ownedVertexs.add(bestVertex.get(i));
                                RulePlayerHelper.EdgeLocation edgeLoc = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                ownedEdges.add(edgeLoc);
                                return action;
                            } else if (foundResources.contains("FOREST") && thisVertexResources.contains("HILLS")) {
                                if (thisVertexResources.contains("HILLS")) {
                                    foundResources.addAll(thisVertexResources);
                                    // System.out.println("Best Vertex: " + bestVertex.get(i).toString() + ", Neighboring Tiles: " + neighboringTiles.toString());
                                    ownedVertexs.add(bestVertex.get(i));
                                    RulePlayerHelper.EdgeLocation edgeLoc = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                    ownedEdges.add(edgeLoc);
                                    return action;
                                } else {
                                    continue;
                                }
                            } else if (foundResources.contains("HILLS") && thisVertexResources.contains("FOREST")) {
                                if (thisVertexResources.contains("FOREST")) {
                                    foundResources.addAll(thisVertexResources);
                                    // System.out.println("Best Vertex: " + bestVertex.get(i).toString() + ", Neighboring Tiles: " + neighboringTiles.toString());
                                    ownedVertexs.add(bestVertex.get(i));
                                    RulePlayerHelper.EdgeLocation edgeLoc = RulePlayerHelper.ActionParser.extractEdgeFromAction(action.toString());
                                    ownedEdges.add(edgeLoc);
                                    return action;
                                } else {
                                    continue;
                                }
                            } else {
                                continue;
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
                    AbstractAction bestAction = null;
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
                    return action; //Should only be one settlement action
                }
                if (possibleBuyRoad.size() > 0) {
                    return getBestRoadAction(possibleBuyRoad, cgs);
                }

                // if (possibleBuyDevelopmentCard.size() > 0) {
                //     return possibleBuyDevelopmentCard.get(rnd.nextInt(possibleBuyDevelopmentCard.size()));
                // }

                // if (possibleTrade.size() > 0) {
                //     return possibleTrade.get(rnd.nextInt(possibleTrade.size()));
                // }

                // System.out.println("Doing nothing");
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
        AbstractAction bestAction = possibleActions.get(0);
        int maxScore = Integer.MIN_VALUE;

        for (AbstractAction action : possibleActions) {
            RulePlayerHelper.EdgeLocation edgeLoc = RulePlayerHelper.ActionParser.extractEdge(action.toString());
            RulePlayerHelper.VertexLocation vertex = getVertexFromEdge(gameState, edgeLoc);
            List<CatanTile> adjacentTiles = RulePlayerHelper.getNeighbouringCatanTiles(gameState, vertex.row, vertex.col, vertex.vertex);

            int score = 0;
            for (CatanTile tile : adjacentTiles) {
                if (tile == null || tile.getTileType().toString().equals("SEA") || tile.getTileType().toString().equals("DESERT")) {
                    continue;
                }

                String type = tile.getTileType().toString();
                int number = tile.getNumber();

                if (!foundResources.contains(type)) {
                    score += 100;
                }
                score += RulePlayerHelper.diceProbabilities.getOrDefault(number, 0);
            }

            if (score > maxScore) {
                maxScore = score;
                bestAction = action;
            }
        }
        if (bestAction == null) {
            return possibleActions.get(rnd.nextInt(possibleActions.size()));
        } else {
            return bestAction;
        }
    }

    public RulePlayerHelper.VertexLocation getVertexFromEdge(CatanGameState gameState, RulePlayerHelper.EdgeLocation edge) {
        List<RulePlayerHelper.VertexLocation> vertexs = RulePlayerHelper.getVerticesOnEdge(gameState, edge);
        RulePlayerHelper.VertexLocation vertexA = vertexs.get(0);
        RulePlayerHelper.VertexLocation vertexB = vertexs.get(1);

        for (RulePlayerHelper.VertexLocation checkingVertex : ownedVertexs) {
            if (checkingVertex.row == vertexA.row && checkingVertex.col == vertexA.col && checkingVertex.vertex == vertexA.vertex) {
                return vertexB;
            } else if (checkingVertex.row == vertexB.row && checkingVertex.col == vertexB.col && checkingVertex.vertex == vertexB.vertex) {
                return vertexA;
            }
        }

        Set<Edge> edgesA = gameState.getGraph().getNodeByID(RulePlayerHelper.tileToBoardNode(vertexA.row, vertexA.col, gameState)[vertexA.vertex]).getEdges();
        // System.out.println("A: " + vertexA.toString());
        // System.out.println("EdgesA: " + edgesA.toString());
        for (Edge edgeA : edgesA) {
            if (edgeA.getOwnerId() == PlayerID) {
                return vertexB;
            }
        }
        return vertexA;
    }
}
