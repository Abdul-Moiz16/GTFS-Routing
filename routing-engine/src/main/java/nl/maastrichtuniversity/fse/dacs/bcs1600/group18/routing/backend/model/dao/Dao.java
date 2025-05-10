package nl.maastrichtuniversity.fse.dacs.bcs1600.group18.routing.backend.model.dao;

import java.sql.SQLException;
import java.util.*;

public interface Dao<T,K> {
    T findById(K id)         throws SQLException;
    List<T>     findAll()               throws SQLException;
    void     bulkLoad(String filePath)               throws SQLException;
}

