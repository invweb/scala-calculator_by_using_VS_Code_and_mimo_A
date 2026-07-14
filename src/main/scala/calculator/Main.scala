package calculator

import scalafx.Includes.*
import scalafx.application.JFXApp3
import scalafx.scene.Scene
import scalafx.scene.control.Button
import scalafx.scene.layout.{GridPane, HBox, VBox}
import scalafx.scene.text.{Font, Text, TextAlignment}
import scalafx.scene.paint.Color
import scalafx.geometry.{Insets, Pos}

object Calculator extends JFXApp3 {
  override def start(): Unit = {
    val display = new Text {
      text = "0"
      font = Font("Arial", 36)
      fill = Color.White
      textAlignment = TextAlignment.Right
    }

    var currentInput = "0"
    var operand1: Double = 0
    var operator: String = ""
    var newInput = true

    def updateDisplay(): Unit = display.text = currentInput

    def onDigit(digit: String): Unit = {
      if (newInput) {
        currentInput = digit
        newInput = false
      } else {
        currentInput = if (currentInput == "0") digit else currentInput + digit
      }
      updateDisplay()
    }

    def onOperator(op: String): Unit = {
      if (operator.nonEmpty && !newInput) onEquals()
      operand1 = currentInput.toDouble
      operator = op
      newInput = true
    }

    def onEquals(): Unit = {
      if (operator.isEmpty) return
      val operand2 = currentInput.toDouble
      val result = operator match {
        case "+" => operand1 + operand2
        case "-" => operand1 - operand2
        case "*" => operand1 * operand2
        case "/" => if (operand2 != 0) operand1 / operand2 else Double.NaN
        case _ => operand2
      }
      currentInput = if (result.isNaN || result.isInfinite) "Error" else {
        val s = result.toString
        if (s.endsWith(".0")) s.dropRight(2) else s
      }
      operator = ""
      newInput = true
      updateDisplay()
    }

    def onClear(): Unit = {
      currentInput = "0"; operand1 = 0; operator = ""; newInput = true
      updateDisplay()
    }

    def onDecimal(): Unit = {
      if (newInput) { currentInput = "0."; newInput = false }
      else if (!currentInput.contains(".")) currentInput += "."
      updateDisplay()
    }

    def onPercent(): Unit = {
      currentInput = (currentInput.toDouble / 100).toString
      newInput = true; updateDisplay()
    }

    def onNegate(): Unit = {
      if (currentInput != "0") {
        currentInput = if (currentInput.startsWith("-")) currentInput.drop(1) else "-" + currentInput
        updateDisplay()
      }
    }

    val digitStyle = "-fx-background-color: #333; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;"
    val opStyle = "-fx-background-color: #FF9500; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;"
    val fnStyle = "-fx-background-color: #A5A5A5; -fx-text-fill: black; -fx-background-radius: 8; -fx-cursor: hand;"

    def digitButton(label: String, w: Double = 60): Button = new Button {
      text = label; font = Font("Arial", 22); prefWidth = w; prefHeight = 55; style = digitStyle
      onAction = _ => onDigit(label)
    }

    def opButton(label: String, op: String): Button = new Button {
      text = label; font = Font("Arial", 22); prefWidth = 60; prefHeight = 55; style = opStyle
      onAction = _ => onOperator(op)
    }

    def fnButton(label: String, action: () => Unit): Button = new Button {
      text = label; font = Font("Arial", 18); prefWidth = 60; prefHeight = 55; style = fnStyle
      onAction = _ => action()
    }

    val displayBox = new VBox {
      padding = Insets(10, 15, 10, 15); alignment = Pos.CenterRight
      style = "-fx-background-color: #1C1C1C;"; children = display; prefHeight = 70
    }

    val buttonGrid = new GridPane {
      hgap = 5; vgap = 5; padding = Insets(10); style = "-fx-background-color: #1C1C1C;"
      add(fnButton("C", () => onClear()), 0, 0)
      add(fnButton("±", () => onNegate()), 1, 0)
      add(fnButton("%", () => onPercent()), 2, 0)
      add(opButton("÷", "/"), 3, 0)
      add(digitButton("7"), 0, 1); add(digitButton("8"), 1, 1); add(digitButton("9"), 2, 1)
      add(opButton("×", "*"), 3, 1)
      add(digitButton("4"), 0, 2); add(digitButton("5"), 1, 2); add(digitButton("6"), 2, 2)
      add(opButton("−", "-"), 3, 2)
      add(digitButton("1"), 0, 3); add(digitButton("2"), 1, 3); add(digitButton("3"), 2, 3)
      add(opButton("+", "+"), 3, 3)
    }

    val bottomRow = new HBox {
      spacing = 5; padding = Insets(0, 10, 10, 10); style = "-fx-background-color: #1C1C1C;"
      children = List(
        digitButton("0", 125),
        new Button {
          text = "."; font = Font("Arial", 22); prefWidth = 60; prefHeight = 55; style = digitStyle
          onAction = _ => onDecimal()
        },
        new Button {
          text = "="; font = Font("Arial", 22); prefWidth = 60; prefHeight = 55; style = opStyle
          onAction = _ => onEquals()
        }
      )
    }

    val mainRoot = new VBox { children = List(displayBox, buttonGrid, bottomRow) }

    stage = new JFXApp3.PrimaryStage {
      title = "Калькулятор"
      scene = new Scene(280, 420) {
        this.root = mainRoot
        stylesheets = List(getClass.getResource("/style.css").toURI.toString)
      }
      resizable = false
    }
  }
}
