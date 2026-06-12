package slimeknights.mantle.command;

import lombok.Getter;
import net.minecraft.network.chat.Component;

/** Port shim: vanilla removed {@code net.minecraft.commands.CommandRuntimeException} in 1.21 */
public class CommandRuntimeException extends RuntimeException {
  @Getter
  private final Component component;

  public CommandRuntimeException(Component component) {
    super(component.getString());
    this.component = component;
  }
}
