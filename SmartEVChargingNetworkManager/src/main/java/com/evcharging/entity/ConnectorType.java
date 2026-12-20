package com.evcharging.entity;

public class ConnectorType {

    private int connectorTypeId;
    private String typeName;

    public ConnectorType() {
    }

    public ConnectorType(int connectorTypeId, String typeName) {
        this.connectorTypeId = connectorTypeId;
        this.typeName = typeName;
    }

    public int getConnectorTypeId() {
        return connectorTypeId;
    }

    public void setConnectorTypeId(int connectorTypeId) {
        this.connectorTypeId = connectorTypeId;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    @Override
    public String toString() {
        return "ConnectorType{id=" + connectorTypeId + ", name=" + typeName + "}";
    }
}
