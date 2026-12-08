package common.protocol;

/**
 * Type of every message between client and server (decision D4).
 * The payload of each type is written next to it.
 */
public enum MessageType {
    CLIENT_HELLO,       // client -> server : String, the client's host name (for the monitor)
    GET_ALL_EQUIPMENT,  // client -> server : null (READ the whole table)
    FILTER_EQUIPMENT,   // client -> server : FilterRequest (READ with a filter)
    UPDATE_EQUIPMENT,   // client -> server : UpdateEquipmentRequest (WRITE one item)
    EQUIPMENT_LIST,     // server -> sender : List<Equipment>, the current table
    UPDATE_SUCCESS,     // server -> sender : Equipment, the item after the update (the client that won)
    CONFLICT,           // server -> sender : List<Equipment>, the current table (the client that lost)
    EQUIPMENT_CHANGED,  // server -> ALL clients (sendToAllClients) : List<Equipment>, the current table
    ERROR               // server -> sender : String, the error message (e.g. the database is unavailable)
}
