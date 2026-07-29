package colores;

public interface ColorOperations<T> {
    T mix(T other);

    T plus(T other);

    String toRgbString();

    String toHex();
}
