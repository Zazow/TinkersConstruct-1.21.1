package slimeknights.mantle.network;

/**
 * Port shim: NeoForge's payload system validates direction per payload type rather than per
 * message. Mantle registers one payload per channel, so this is documentation-only now.
 */
public enum NetworkDirection {
  PLAY_TO_CLIENT,
  PLAY_TO_SERVER
}
