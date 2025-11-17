package com.control.empleados.control_empleados.service;

import com.control.empleados.control_empleados.model.Empleado;
import com.control.empleados.control_empleados.repository.EmpleadoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmpleadoServiceImpl implements EmpleadoService{
    @Autowired
    EmpleadoRepository empleadoRepository;


    @Override
    public Empleado guardarEmpleado(Empleado empleado) {
        return empleadoRepository.save(empleado);
    }

    @Override
    @Transactional
    public List<Empleado> listarEmpleados() {
        return empleadoRepository.findAll();
    }

    @Override
    public Empleado obtenerEmpleadoPorId(Long id) {
        return empleadoRepository.findById(id).orElseThrow();
    }

    @Override
    public Empleado actualizarEmpleado(Long id, Empleado empleado) {
        Empleado empleadoExistente = empleadoRepository.findById(id).orElseThrow();
        empleado.setId(empleadoExistente.getId());
        return empleadoRepository.save(empleado);
    }

    @Override
    public void eliminarEmpleado(Long id) {
        Optional<Empleado> empleadoExistente = empleadoRepository.findById(id);
        if (empleadoExistente.isPresent()){
            empleadoRepository.delete(empleadoExistente.orElseThrow());
        }

    }

    @Override
    public Page<Empleado> listarEmpleadosPaginados(Pageable pageable) {
        return empleadoRepository.findAll(pageable);
    }


}
