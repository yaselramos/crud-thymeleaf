package com.control.empleados.control_empleados.service;

import com.control.empleados.control_empleados.model.Empleado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmpleadoService {
    Empleado  guardarEmpleado(Empleado empleado);
    List<Empleado> listarEmpleados();
    Empleado obtenerEmpleadoPorId(Long id);
    Empleado actualizarEmpleado(Long id,Empleado empleado);
    void eliminarEmpleado(Long id);
    Page<Empleado> listarEmpleadosPaginados(Pageable pageable);
}
