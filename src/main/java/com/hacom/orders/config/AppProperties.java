package com.hacom.orders.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.config
 * @class AppProperties
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private final Mongo mongodb = new Mongo();
    private final Webflux webflux = new Webflux();
    private final Smpp smpp = new Smpp();

    public Mongo getMongodb() {
        return mongodb;
    }

    public Webflux getWebflux() {
        return webflux;
    }

    public Smpp getSmpp() {
        return smpp;
    }

    public static class Mongo {
        private String uri;
        private String database;

        public String getUri() {
            return uri;
        }

        public void setUri(String uri) {
            this.uri = uri;
        }

        public String getDatabase() {
            return database;
        }

        public void setDatabase(String database) {
            this.database = database;
        }
    }

    public static class Webflux {
        private int port;

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }
    }

    public static class Smpp {
        private boolean enabled;
        private String host;
        private int port;
        private String systemId;
        private String password;
        private String systemType;
        private String sourceAddress;
        private byte sourceTon = 3;
        private byte sourceNpi = 0;
        private byte destTon = 1;
        private byte destNpi = 1;
        private long bindTimeoutMillis = 10000;
        private long requestTimeoutMillis = 10000;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getSystemId() {
            return systemId;
        }

        public void setSystemId(String systemId) {
            this.systemId = systemId;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getSystemType() {
            return systemType;
        }

        public void setSystemType(String systemType) {
            this.systemType = systemType;
        }

        public String getSourceAddress() {
            return sourceAddress;
        }

        public void setSourceAddress(String sourceAddress) {
            this.sourceAddress = sourceAddress;
        }

        public byte getSourceTon() {
            return sourceTon;
        }

        public void setSourceTon(byte sourceTon) {
            this.sourceTon = sourceTon;
        }

        public byte getSourceNpi() {
            return sourceNpi;
        }

        public void setSourceNpi(byte sourceNpi) {
            this.sourceNpi = sourceNpi;
        }

        public byte getDestTon() {
            return destTon;
        }

        public void setDestTon(byte destTon) {
            this.destTon = destTon;
        }

        public byte getDestNpi() {
            return destNpi;
        }

        public void setDestNpi(byte destNpi) {
            this.destNpi = destNpi;
        }

        public long getBindTimeoutMillis() {
            return bindTimeoutMillis;
        }

        public void setBindTimeoutMillis(long bindTimeoutMillis) {
            this.bindTimeoutMillis = bindTimeoutMillis;
        }

        public long getRequestTimeoutMillis() {
            return requestTimeoutMillis;
        }

        public void setRequestTimeoutMillis(long requestTimeoutMillis) {
            this.requestTimeoutMillis = requestTimeoutMillis;
        }
    }
}
