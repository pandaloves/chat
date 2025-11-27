package se.jensen.meiying.chat.dto;

import java.util.Objects;

public class UserEventDTO {
    private final String type;
    private final Object payload;

    public UserEventDTO(String type, Object payload) {
        this.type = type;
        this.payload = payload;
    }

    public static UserEventDTO of(String type, Object payload) {
        return new UserEventDTO(type, payload);
    }

    public String getType() {
        return type;
    }

    public Object getPayload() {
        return payload;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserEventDTO that = (UserEventDTO) o;
        return Objects.equals(type, that.type) && Objects.equals(payload, that.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, payload);
    }

    @Override
    public String toString() {
        return "UserEventDTO{" +
                "type='" + type + '\'' +
                ", payload=" + payload +
                '}';
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String type;
        private Object payload;

        public Builder type(String type) {
            this.type = type;
            return this;
        }

        public Builder payload(Object payload) {
            this.payload = payload;
            return this;
        }

        public UserEventDTO build() {
            return new UserEventDTO(type, payload);
        }
    }
}