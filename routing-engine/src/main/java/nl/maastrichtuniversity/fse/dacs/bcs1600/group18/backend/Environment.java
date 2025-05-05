package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.backend;

import io.github.cdimascio.dotenv.Dotenv;

public class Environment 
{
    // Static variable reference of single_instance
    // of type Singleton
    private static Environment single_instance = null;

    // Declaring a variable of type String
    public Dotenv dotenv;

    // Constructor
    // Here we will be creating private constructor
    // restricted to this class itself
    private Environment()
    {
        this.dotenv = Dotenv.configure()
        .directory("./routing-engine/")
        .ignoreIfMalformed()
        .ignoreIfMissing()
        .load();
    }

    // Static method
    // Static method to create instance of Singleton class
    public static synchronized Environment getInstance()
    {
        if (single_instance == null)
            single_instance = new Environment();

        return single_instance;
    }
}