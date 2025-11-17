package com.control.empleados.control_empleados.controller;

import com.control.empleados.control_empleados.model.Empleado;
import com.control.empleados.control_empleados.reportes.EmpleadoExporterExcel;
import com.control.empleados.control_empleados.reportes.EmpleadoPdf;
import com.control.empleados.control_empleados.service.EmpleadoService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import com.lowagie.text.DocumentException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/api/empleados")
public class EmpleadoController {
    @Autowired
    EmpleadoService empleadoService;

    @GetMapping
    @ResponseBody
    public ResponseEntity<List<Empleado>> listarEmpleados(){
        return ResponseEntity.ok().body(empleadoService.listarEmpleados());
    }

    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Empleado> obtenerEmpleado(@PathVariable Long id) {
        Optional<Empleado> empleado= Optional.ofNullable(empleadoService.obtenerEmpleadoPorId(id));
        return empleado.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseBody
    public ResponseEntity<Empleado> guardarEmpleado(@RequestBody Empleado empleado){
        return ResponseEntity.ok().body(empleadoService.guardarEmpleado(empleado));
    }
    @PutMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Empleado> actualizarEmpleado(@PathVariable Long id, @RequestBody Empleado empleado){
        return ResponseEntity.ok().body(empleadoService.actualizarEmpleado(id,empleado));
    }
    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Void> eliminarEmpleado(@PathVariable Long id) {
        empleadoService.eliminarEmpleado(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/page")
    public String getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size, Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Empleado> empleados = empleadoService.listarEmpleadosPaginados(pageable);

        model.addAttribute("empleados", empleados.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", empleados.getTotalPages());
        model.addAttribute("totalItems", empleados.getTotalElements());
        model.addAttribute("titulo", "Listado de empleado");
        return "listar";
    }

    @GetMapping("/ver/{id}")
    public String getEmpleado(@PathVariable Long id, Map<String, Object> model, RedirectAttributes flash) {
        Optional<Empleado> empleado= Optional.ofNullable(empleadoService.obtenerEmpleadoPorId(id));
        if (empleado.isEmpty()) {
            flash.addFlashAttribute("error", "El empleado no existe en la base de datos");
            return "redirect:/api/empleados/page";
        }
        model.put("empleado", empleado.get());
        model.put("titulo", "Detalle del empleado: " + empleado.get().getNombre());
        return "ver";
    }
    @GetMapping("/form")
    public String mostrarFormularioCrear(Map<String, Object> model) {
        Empleado empleado = new Empleado();
        model.put("empleado", empleado);
        model.put("titulo", "Formulario de empleado");
        return "form";
    }
    @PostMapping("/form")
    public String guardarEmpleado( @Valid @ModelAttribute("empleado") Empleado empleado,
                                      BindingResult result,
                                      Model model,
                                      RedirectAttributes flash,
                                      SessionStatus status) {
        if (result.hasErrors()) {
            model.addAttribute("titulo", "Formulario de empleado");
            return "form";
        }
        String exito = (empleado.getId() != null) ? "Empleado editado con éxito" : "Empleado creado con éxito";
        empleadoService.guardarEmpleado(empleado);
        status.setComplete();
        flash.addFlashAttribute("success", exito);
        return "redirect:/api/empleados/page";
    }
    @GetMapping("/form/{id}")
    public String editarEmpleado(@PathVariable Long id,Model model, RedirectAttributes flash) {
        Optional<Empleado> empleado= Optional.ofNullable(empleadoService.obtenerEmpleadoPorId(id));
        if (empleado.isEmpty()) {
            flash.addFlashAttribute("error", "El empleado no existe en la base de datos");
            return "redirect:/api/empleados/page";
        }
        model.addAttribute("empleado", empleadoService.actualizarEmpleado(id, empleado.get()));
        model.addAttribute("titulo", "Editar empleado");
        return "form";
    }
    @GetMapping("/eliminar/{id}")
    public String eliminarEmpleado(@PathVariable Long id,RedirectAttributes flash) {
        Optional<Empleado> empleado= Optional.ofNullable(empleadoService.obtenerEmpleadoPorId(id));
        if (empleado.isEmpty()) {
            flash.addFlashAttribute("error", "El empleado no existe en la base de datos");
            return "redirect:/api/empleados/page";
        }
         empleadoService.eliminarEmpleado(id);
        flash.addFlashAttribute("success", "Empleado eliminado con éxito");
        return "redirect:/api/empleados/page";
    }
    @GetMapping("/exportarpdf")
    public void exportarListadoDeEmpleadosEnPDF(HttpServletResponse response) throws DocumentException, IOException {
        response.setContentType("application/pdf");

        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String fechaActual = dateFormatter.format(new Date());

        String cabecera = "Content-Disposition";
        String valor = "attachment; filename=Empleados_" + fechaActual + ".pdf";

        response.setHeader(cabecera, valor);

        List<Empleado> empleados = empleadoService.listarEmpleados();

        EmpleadoPdf exporter = new EmpleadoPdf(empleados);
        exporter.exportar(response);
    }

    @GetMapping("/exportarxls")
    public void exportarListadoDeEmpleadosEnExcel(HttpServletResponse response) throws DocumentException, IOException {
        response.setContentType("application/octet-stream");

        DateFormat dateFormatter = new SimpleDateFormat("yyyy-MM-dd_HH:mm:ss");
        String fechaActual = dateFormatter.format(new Date());

        String cabecera = "Content-Disposition";
        String valor = "attachment; filename=Empleados_" + fechaActual + ".xlsx";

        response.setHeader(cabecera, valor);

        List<Empleado> empleados = empleadoService.listarEmpleados();

        EmpleadoExporterExcel exporter = new EmpleadoExporterExcel(empleados);
        exporter.exportar(response);
    }

}
