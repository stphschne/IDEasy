package com.devonfw.ide.gui.core.mainwindow.console;


import java.text.MessageFormat;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import javafx.scene.layout.VBox;

import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.StyleClassedTextArea;
import java.util.Locale;

import javafx.collections.ListChangeListener.Change;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;

import javafx.scene.control.Label;

import com.devonfw.ide.gui.core.service.NlsService;
import com.devonfw.tools.ide.log.IdeLogEntry;
import com.devonfw.tools.ide.log.IdeLogLevel;

/**
 * View of the console
 */
public class ConsoleView {

  private final NlsService nlsService;
  private final ConsoleViewModel viewModel;

  @FXML
  private Button clearButton;

  @FXML
  private CheckBox autoScrollCheckBox;
  @FXML
  private VBox rootBox;
  @FXML
  private Label lineCountLabel;
  @FXML
  private StyleClassedTextArea consoleArea;

  /// @param viewModel console view model injection
  /// @param nlsService nlsService injection
  public ConsoleView(ConsoleViewModel viewModel, NlsService nlsService) {
    this.viewModel = viewModel;
    this.nlsService = nlsService;
  }

  @FXML
  private void initialize() {


    setupConsole();
    setupEventHandlers();

    autoScrollCheckBox.selectedProperty().bindBidirectional(viewModel.autoScrollEnabledProperty());

    lineCountLabel.textProperty().bind(viewModel.lineCountProperty().asString().map(s -> MessageFormat.format(nlsService.get("console_line_count"), s)));
  }

  /**
   * Sets up the ListView with a custom cell factory for colored log levels.
   */
  private void setupConsole() {

    consoleArea.setEditable(false);
    consoleArea.setWrapText(true);
    consoleArea.getStyleClass().add("log-entry");
    viewModel.logEntries().forEach(this::appendLog);

    viewModel.logEntries().addListener(this::handleLogChange);
    consoleArea.setPrefHeight(Region.USE_COMPUTED_SIZE);
    consoleArea.setMinHeight(0);
  }

  /**
   * Sets up event handlers for the buttons.
   */
  private void setupEventHandlers() {

    clearButton.setOnAction(_ -> viewModel.clearConsole());
  }

  /**
   * Scrolls to the end of the console.
   */

  private static String toStyleClass(IdeLogLevel level) {

    return level.name().toLowerCase(Locale.ROOT);
  }
  private void handleLogChange(Change<? extends IdeLogEntry> change) {

    while (change.next()) {
      if (change.wasRemoved() && viewModel.logEntries().isEmpty()) {
        consoleArea.clear();
        return;
      }
      if (change.wasAdded()) {

        for (IdeLogEntry entry : change.getAddedSubList()) {
          appendLog(entry);
        }

        if (viewModel.autoScrollEnabledProperty().get()) {
          consoleArea.moveTo(consoleArea.getLength());
          consoleArea.requestFollowCaret();
        }
      }
    }
  }
  public void appendLog(IdeLogEntry entry) {
    int start = consoleArea.getLength();

    consoleArea.appendText(entry.displayValue() + "\n");

    int end = consoleArea.getLength();

    if (entry.level() != null) {
      consoleArea.setStyleClass(start, end, toStyleClass(entry.level()));
    }
  }
}
