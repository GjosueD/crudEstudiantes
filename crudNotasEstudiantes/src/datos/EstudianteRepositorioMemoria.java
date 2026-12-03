package datos;

import modelo.Estudiante;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementación directa en memoria del repositorio de estudiantes.
 * Capa: Datos.
 * Conserva el orden de inserción mediante LinkedHashMap y almacena copias defensivas
 * para evitar modificaciones externas accidentales sin pasar por EstudianteServicio.
 */
public class EstudianteRepositorioMemoria implements EstudianteRepositorio {

    private final Map<String, Estudiante> almacen = new LinkedHashMap<>();

    @Override
    public void guardar(Estudiante estudiante) {
        if (estudiante == null || estudiante.getId() == null) {
            throw new IllegalArgumentException("El estudiante y su ID no pueden ser nulos.");
        }
        String clave = estudiante.getId().trim().toUpperCase();
        almacen.put(clave, new Estudiante(estudiante));
    }

    @Override
    public Estudiante buscarPorId(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        Estudiante encontrado = almacen.get(id.trim().toUpperCase());
        return encontrado != null ? new Estudiante(encontrado) : null;
    }

    @Override
    public List<Estudiante> listar() {
        List<Estudiante> copia = new ArrayList<>(almacen.size());
        for (Estudiante e : almacen.values()) {
            copia.add(new Estudiante(e));
        }
        return copia;
    }

    @Override
    public boolean actualizar(Estudiante estudiante) {
        if (estudiante == null || estudiante.getId() == null) {
            return false;
        }
        String clave = estudiante.getId().trim().toUpperCase();
        if (!almacen.containsKey(clave)) {
            return false;
        }
        almacen.put(clave, new Estudiante(estudiante));
        return true;
    }

    @Override
    public boolean eliminar(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        return almacen.remove(id.trim().toUpperCase()) != null;
    }
}
