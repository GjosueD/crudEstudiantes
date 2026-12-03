package datos;

import modelo.Estudiante;
import java.util.List;

/**
 * Contrato de persistencia para la capa de acceso a datos.
 * Capa: Datos.
 * Permite desacoplar la lógica de negocio del mecanismo concreto de almacenamiento.
 */
public interface EstudianteRepositorio {

    void guardar(Estudiante estudiante);

    Estudiante buscarPorId(String id);

    List<Estudiante> listar();

    boolean actualizar(Estudiante estudiante);

    boolean eliminar(String id);
}
