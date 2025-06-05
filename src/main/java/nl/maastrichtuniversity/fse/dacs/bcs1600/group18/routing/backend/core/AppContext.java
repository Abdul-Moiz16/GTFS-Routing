package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.core;

import javax.sql.DataSource;

import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.RoutingEngine;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.DbConnection;
import nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.db.SchemaManager;

public final class AppContext implements AutoCloseable {

    private static  AppContext instance=null;

    private final SchemaManager schema;
    private final RoutingEngine routingEngine;
    

    private AppContext() {
        this.schema = new SchemaManager();
        this.routingEngine=new RoutingEngine();
    }

    public static AppContext open() {          // <— factory
        return new AppContext();
    }
    public RoutingEngine getRoutingEngine() {           // expose for DAOs / Services
        return routingEngine;
    }
    public static synchronized AppContext getInstance(){
        if(instance==null){
            instance=new AppContext();
        }
        return instance;
    }

    @Override
    public void close() {
        schema.close();                        // drops tables & closes DS
    }
}
