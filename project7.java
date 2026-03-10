import java.util.*;

interface Device {
    void turnOn();
    void turnOff();
    String getName();
}

// Конкретні прилади
class Light implements Device {
    @Override public void turnOn() { System.out.println("Світло: УВІМКНЕНО"); }
    @Override public void turnOff() { System.out.println("Світло: ВИМКНЕНО"); }
    @Override public String getName() { return "Світло"; }
}

class Boiler implements Device {
    @Override public void turnOn() { System.out.println(" Котел: УВІМКНЕНО (нагрів води)"); }
    @Override public void turnOff() { System.out.println("Котел: ВИМКНЕНО"); }
    @Override public String getName() { return "Котел"; }
}

class AirConditioner implements Device {
    @Override public void turnOn() { System.out.println("Кондиціонер: УВІМКНЕНО (охолодження)"); }
    @Override public void turnOff() { System.out.println("Кондиціонер: ВИМКНЕНО"); }
    @Override public String getName() { return "Кондиціонер"; }
}

// Інтерфейс Команди
interface Command {
  void execute();
  void undo();
}

// Універсальна команда для УВІМКНЕННЯ будь-якого приладу
class TurnOnCommand implements Command {
  private Device device;

  public TurnOnCommand(Device device) {
      this.device = device;
  }

  @Override
  public void execute() {
      device.turnOn();
  }

  @Override
  public void undo() {
      System.out.print("Відміна дії: ");
      device.turnOff();
  }
}

// Універсальна команда для ВИМКНЕННЯ будь-якого приладу
class TurnOffCommand implements Command {
  private Device device;

  public TurnOffCommand(Device device) {
      this.device = device;
  }

  @Override
  public void execute() {
      device.turnOff();
  }

  @Override
  public void undo() {
      System.out.print("Відміна дії: ");
      device.turnOn();
  }
}

class SmartRoomController {
  // Стек зберігає історію виконаних команд 
  private Stack<Command> history = new Stack<>();

  // Виконання команди вручну або за графіком
  public void executeCommand(Command cmd) {
      cmd.execute();
      history.push(cmd); // Зберігаємо команду в історію після виконання
  }

  // Відміна останньої дії
  public void undoLastAction() {
      if (!history.isEmpty()) {
          Command lastCommand = history.pop();
          lastCommand.undo();
      } else {
          System.out.println("Історія порожня. Немає чого відміняти.");
      }
  }
}

public class project7 {
  public static void main(String[] args) {
      Device light = new Light();
      Device boiler = new Boiler();
      Device ac = new AirConditioner();

      Map<String, Device> devicesMap = new HashMap<>();
      devicesMap.put("Світло", light);
      devicesMap.put("Котел", boiler);
      devicesMap.put("Кондиціонер", ac);

      SmartRoomController controller = new SmartRoomController();

      
      List<String> schedule = Arrays.asList(
          "Котел - вкл - 06:00",
          "Світло - вкл - 07:00",
          "Кондиціонер - вкл - 12:00",
          "Котел - викл - 13:00"
      );

      System.out.println("ВИКОНАННЯ ГРАФІКА ");
      for (String task : schedule) {
          // Парсинг рядка розкладу
          String[] parts = task.split(" - ");
          String deviceName = parts[0];
          String action = parts[1];
          String time = parts[2];

          Device targetDevice = devicesMap.get(deviceName);
          if (targetDevice != null) {
              System.out.print("[" + time + "] ");
              Command cmd = action.equals("вкл") ? 
                            new TurnOnCommand(targetDevice) : 
                            new TurnOffCommand(targetDevice);
              
              controller.executeCommand(cmd);
          }
      }

      System.out.println("\nРУЧНЕ КЕРУВАННЯ");
      System.out.println("[18:30] Користувач власноруч вимикає світло:");
      Command manualLightOff = new TurnOffCommand(light);
      controller.executeCommand(manualLightOff);

      // Відміна останніх дій (Undo)
      System.out.println("\n ВІДМІНА ОСТАННІХ ДІЙ (UNDO)");
      System.out.println("Користувач натискає кнопку 'Скасувати' 3 рази:");
      controller.undoLastAction(); 
      controller.undoLastAction(); 
      controller.undoLastAction(); 
  }
}