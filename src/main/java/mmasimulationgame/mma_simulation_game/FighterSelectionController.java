package mmasimulationgame.mma_simulation_game;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for Mortal Kombat-style fighter selection screen.
 *
 * Features:
 * - Grid of fighter portraits (10 per row, scrollable)
 * - Full-fill images (no aspect ratio preservation)
 * - Auto-scaling fighter names
 * - Keyboard navigation (arrow keys)
 * - Click or Enter to select fighters
 * - Large preview displays for selected fighters
 * - Unselect button to reset selection
 *
 * @author MMA Simulation Game
 * @version 2.1
 */
public class FighterSelectionController {

    // ========================================
    // FXML UI COMPONENTS
    // ========================================

    @FXML
    private GridPane fighterGrid;

    @FXML
    private ScrollPane gridScrollPane;

    @FXML
    private ImageView fighterAImage;

    @FXML
    private ImageView fighterBImage;

    @FXML
    private Text fighterANameText;

    @FXML
    private Text fighterBNameText;

    @FXML
    private Label errorLabel;

    @FXML
    private Button unselectButton;

    @FXML
    private Button startFightButton;

    // ========================================
    // DATA STORAGE
    // ========================================

    private List<FighterDatabase.FighterData> allFighters;
    private Map<Integer, FighterDatabase.FighterData> fighterDataCache;
    private List<FighterPortrait> fighterPortraits;

    private FighterDatabase.FighterData selectedFighterA;
    private FighterDatabase.FighterData selectedFighterB;

    private int currentHighlightIndex = 0;
    private FighterPortrait currentlyHighlighted;

    // Constants
    private static final int FIGHTERS_PER_ROW = 10;
    private static final int PORTRAIT_SIZE = 80;
    private static final String NORMAL_STYLE = "-fx-stroke: #444444; -fx-stroke-width: 2;";
    private static final String HIGHLIGHT_STYLE = "-fx-stroke: #FFD700; -fx-stroke-width: 4;";
    private static final String SELECTED_A_STYLE = "-fx-stroke: #FFD700; -fx-stroke-width: 4;";
    private static final String SELECTED_B_STYLE = "-fx-stroke: #4169E1; -fx-stroke-width: 4;";

    // ========================================
    // INITIALIZATION
    // ========================================

    @FXML
    public void initialize() {
        // Initialize database
        FighterDatabase.initialize();

        // Load fighter data
        loadFighterDataCache();
        allFighters = FighterDatabase.getAllFighters();
        fighterPortraits = new ArrayList<>();

        if (allFighters.isEmpty()) {
            errorLabel.setText("No fighters found in database!");
            return;
        }

        // Build the grid
        buildFighterGrid();

        // Setup keyboard navigation
        setupKeyboardNavigation();

        // Highlight first fighter
        if (!fighterPortraits.isEmpty()) {
            highlightFighter(0);
        }

        System.out.println("Fighter selection screen loaded with " + allFighters.size() + " fighters");
    }

    /**
     * Loads all fighter data into cache for quick access.
     */
    private void loadFighterDataCache() {
        fighterDataCache = new HashMap<>();
        List<FighterDatabase.FighterData> fighters = FighterDatabase.getAllFighters();

        for (FighterDatabase.FighterData fighter : fighters) {
            fighterDataCache.put(fighter.id, fighter);
        }
    }

    /**
     * Builds the fighter selection grid.
     */
    private void buildFighterGrid() {
        fighterGrid.getChildren().clear();
        fighterPortraits.clear();

        int row = 0;
        int col = 0;

        for (FighterDatabase.FighterData fighter : allFighters) {
            FighterPortrait portrait = new FighterPortrait(fighter);
            fighterPortraits.add(portrait);

            fighterGrid.add(portrait.getContainer(), col, row);

            col++;
            if (col >= FIGHTERS_PER_ROW) {
                col = 0;
                row++;
            }
        }
    }

    /**
     * Sets up keyboard navigation for the grid.
     */
    private void setupKeyboardNavigation() {
        gridScrollPane.setOnKeyPressed(this::handleKeyPress);
        gridScrollPane.setFocusTraversable(true);
        gridScrollPane.requestFocus();
    }

    /**
     * Handles keyboard input for navigation and selection.
     */
    private void handleKeyPress(KeyEvent event) {
        int fighterCount = fighterPortraits.size();
        if (fighterCount == 0) return;

        KeyCode code = event.getCode();

        switch (code) {
            case RIGHT:
                if (currentHighlightIndex < fighterCount - 1) {
                    highlightFighter(currentHighlightIndex + 1);
                }
                event.consume();
                break;

            case LEFT:
                if (currentHighlightIndex > 0) {
                    highlightFighter(currentHighlightIndex - 1);
                }
                event.consume();
                break;

            case DOWN:
                int nextRowIndex = currentHighlightIndex + FIGHTERS_PER_ROW;
                if (nextRowIndex < fighterCount) {
                    highlightFighter(nextRowIndex);
                }
                event.consume();
                break;

            case UP:
                int prevRowIndex = currentHighlightIndex - FIGHTERS_PER_ROW;
                if (prevRowIndex >= 0) {
                    highlightFighter(prevRowIndex);
                }
                event.consume();
                break;

            case ENTER:
            case SPACE:
                if (currentlyHighlighted != null) {
                    selectFighter(currentlyHighlighted.fighterData);
                }
                event.consume();
                break;
        }
    }

    /**
     * Highlights a fighter at the specified index.
     */
    private void highlightFighter(int index) {
        // Remove previous highlight
        if (currentlyHighlighted != null) {
            currentlyHighlighted.removeHighlight();
        }

        // Set new highlight
        currentHighlightIndex = index;
        currentlyHighlighted = fighterPortraits.get(index);
        currentlyHighlighted.setHighlight();

        // Scroll to make visible
        scrollToFighter(index);
    }

    /**
     * Scrolls the grid to make the fighter visible.
     */
    private void scrollToFighter(int index) {
        int row = index / FIGHTERS_PER_ROW;
        int totalRows = (int) Math.ceil((double) fighterPortraits.size() / FIGHTERS_PER_ROW);

        if (totalRows <= 2) return; // No need to scroll if 2 rows or less

        double scrollPosition = (double) row / (totalRows - 1);
        gridScrollPane.setVvalue(scrollPosition);
    }

    // ========================================
    // FIGHTER SELECTION
    // ========================================

    /**
     * Selects a fighter (Fighter A or Fighter B).
     */
    private void selectFighter(FighterDatabase.FighterData fighter) {
        errorLabel.setText("");

        if (selectedFighterA == null) {
            // Select Fighter A
            selectedFighterA = fighter;
            updateFighterADisplay();
            unselectButton.setDisable(false);
            System.out.println("Selected Fighter A: " + fighter.name);

        } else if (selectedFighterB == null) {
            // Check if trying to select same fighter
            if (selectedFighterA.id == fighter.id) {
                errorLabel.setText("Please select a different fighter for Fighter B");
                return;
            }

            // Select Fighter B
            selectedFighterB = fighter;
            updateFighterBDisplay();
            startFightButton.setDisable(false);
            System.out.println("Selected Fighter B: " + fighter.name);

        } else {
            errorLabel.setText("Both fighters already selected! Use UNSELECT to change selection.");
        }

        // Update portrait borders
        updatePortraitBorders();
    }

    /**
     * Updates Fighter A display with auto-scaling text.
     */
    private void updateFighterADisplay() {
        if (selectedFighterA == null) {
            fighterANameText.setText("FIGHTER A");
            setAutoScaleFont(fighterANameText, 24);
            fighterAImage.setImage(null);
            return;
        }

        fighterANameText.setText(selectedFighterA.name.toUpperCase());
        setAutoScaleFont(fighterANameText, 24);
        loadImageForFighter(selectedFighterA, fighterAImage);
    }

    /**
     * Updates Fighter B display with auto-scaling text.
     */
    private void updateFighterBDisplay() {
        if (selectedFighterB == null) {
            fighterBNameText.setText("FIGHTER B");
            setAutoScaleFont(fighterBNameText, 24);
            fighterBImage.setImage(null);
            return;
        }

        fighterBNameText.setText(selectedFighterB.name.toUpperCase());
        setAutoScaleFont(fighterBNameText, 24);
        loadImageForFighter(selectedFighterB, fighterBImage);
    }

    /**
     * Auto-scales font size to fit text within container.
     */
    private void setAutoScaleFont(Text textNode, double maxFontSize) {
        double fontSize = maxFontSize;
        textNode.setStyle(textNode.getStyle() + "; -fx-font-size: " + fontSize + "px;");

        // Reduce font size until text fits
        while (textNode.getBoundsInLocal().getWidth() > 240 && fontSize > 8) {
            fontSize -= 1;
            textNode.setStyle(textNode.getStyle().replaceAll("-fx-font-size: \\d+px",
                    "-fx-font-size: " + fontSize + "px"));
        }
    }

    /**
     * Loads an image for a fighter (fills entire box).
     */
    private void loadImageForFighter(FighterDatabase.FighterData fighter, ImageView imageView) {
        if (fighter == null || fighter.fightPicture == null) return;

        try {
            Image image = new Image(
                    getClass().getResourceAsStream("images/" + fighter.fightPicture)
            );

            if (image.isError()) {
                System.err.println("Failed to load image: images/" + fighter.fightPicture);
            } else {
                imageView.setImage(image);
            }
        } catch (Exception e) {
            System.err.println("Exception loading image: " + e.getMessage());
        }
    }

    /**
     * Updates all portrait borders to show selection state.
     */
    private void updatePortraitBorders() {
        for (FighterPortrait portrait : fighterPortraits) {
            if (selectedFighterA != null && portrait.fighterData.id == selectedFighterA.id) {
                portrait.setSelected(true, false);
            } else if (selectedFighterB != null && portrait.fighterData.id == selectedFighterB.id) {
                portrait.setSelected(false, true);
            } else {
                portrait.setSelected(false, false);
            }
        }
    }

    // ========================================
    // BUTTON HANDLERS
    // ========================================

    /**
     * Unselects the current selection.
     */
    @FXML
    private void onUnselectClick() {
        selectedFighterA = null;
        selectedFighterB = null;

        updateFighterADisplay();
        updateFighterBDisplay();
        updatePortraitBorders();

        unselectButton.setDisable(true);
        startFightButton.setDisable(true);

        errorLabel.setText("");
        System.out.println("Selection cleared");
    }

    /**
     * Confirms selection and starts fight.
     */
    @FXML
    private void onConfirmClick() {
        if (selectedFighterA == null || selectedFighterB == null) {
            errorLabel.setText("Please select both fighters");
            return;
        }

        try {
            // Load fight screen
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("fight-screen.fxml")
            );
            Parent root = loader.load();

            // Get the fight controller and set the selected fighters
            FightController fightController = loader.getController();
            fightController.setFighters(selectedFighterA.id, selectedFighterB.id);

            // Get current stage and switch scenes
            Stage stage = (Stage) startFightButton.getScene().getWindow();
            Scene scene = new Scene(root, 1000, 700);
            stage.setScene(scene);
            stage.setTitle("MMA Simulation - Fight");

            System.out.println("Starting fight: " + selectedFighterA.name + " vs " + selectedFighterB.name);

        } catch (IOException e) {
            errorLabel.setText("Error loading fight screen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Goes back to main menu.
     */
    @FXML
    private void onBackClick() {
        Stage stage = (Stage) startFightButton.getScene().getWindow();
        stage.close();
    }

    // ========================================
    // INNER CLASS - FIGHTER PORTRAIT
    // ========================================

    /**
     * Represents a single fighter portrait in the grid.
     */
    private class FighterPortrait {
        private final FighterDatabase.FighterData fighterData;
        private final StackPane container;
        private final Rectangle border;
        private final ImageView imageView;

        public FighterPortrait(FighterDatabase.FighterData fighter) {
            this.fighterData = fighter;

            // Create container
            container = new StackPane();
            container.setPrefSize(PORTRAIT_SIZE, PORTRAIT_SIZE);
            container.setAlignment(Pos.CENTER);

            // Create border
            border = new Rectangle(PORTRAIT_SIZE, PORTRAIT_SIZE);
            border.setFill(javafx.scene.paint.Color.web("#1a1a1a"));
            border.setStyle(NORMAL_STYLE);

            // Create image (fill entire box)
            imageView = new ImageView();
            imageView.setFitWidth(PORTRAIT_SIZE);
            imageView.setFitHeight(PORTRAIT_SIZE);
            imageView.setPreserveRatio(false);  // Fill entire box
            imageView.setSmooth(true);

            // Load fighter image
            loadPortraitImage();

            // Add to container
            container.getChildren().addAll(border, imageView);

            // Setup click handler
            container.setOnMouseClicked(e -> {
                highlightFighter(fighterPortraits.indexOf(this));
                selectFighter(fighterData);
            });

            // Setup hover effect
            container.setOnMouseEntered(e -> {
                if (currentlyHighlighted != this) {
                    highlightFighter(fighterPortraits.indexOf(this));
                }
            });
        }

        private void loadPortraitImage() {
            if (fighterData.fightPicture != null) {
                try {
                    Image image = new Image(
                            getClass().getResourceAsStream("images/" + fighterData.fightPicture)
                    );
                    if (!image.isError()) {
                        imageView.setImage(image);
                    }
                } catch (Exception e) {
                    System.err.println("Failed to load portrait for: " + fighterData.name);
                }
            }
        }

        public StackPane getContainer() {
            return container;
        }

        public void setHighlight() {
            if (selectedFighterA != null && fighterData.id == selectedFighterA.id) {
                // Already selected as Fighter A
                return;
            }
            if (selectedFighterB != null && fighterData.id == selectedFighterB.id) {
                // Already selected as Fighter B
                return;
            }
            border.setStyle(HIGHLIGHT_STYLE);
        }

        public void removeHighlight() {
            if (selectedFighterA != null && fighterData.id == selectedFighterA.id) {
                border.setStyle(SELECTED_A_STYLE);
            } else if (selectedFighterB != null && fighterData.id == selectedFighterB.id) {
                border.setStyle(SELECTED_B_STYLE);
            } else {
                border.setStyle(NORMAL_STYLE);
            }
        }

        public void setSelected(boolean isA, boolean isB) {
            if (isA) {
                border.setStyle(SELECTED_A_STYLE);
            } else if (isB) {
                border.setStyle(SELECTED_B_STYLE);
            } else {
                border.setStyle(NORMAL_STYLE);
            }
        }
    }
}