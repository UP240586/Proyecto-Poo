// PATRON COMMAND: cada opcion del menu es un "comando" (un objeto con un metodo ejecutar()).
// Todas las opciones se tratan igual: Main solo llama a ejecutar().
public abstract class Comando {
    abstract void ejecutar();
}
