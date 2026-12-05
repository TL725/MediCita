package com.medicita.medicita.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// El "mesero" de las páginas (como web.php en Laravel)
@Controller
public class VistaController {

    @GetMapping("/login")
    public String login() {
        return "login";                 // abre templates/login.html
    }

    @GetMapping("/registro")
    public String registro() {
        return "registro";              // abre templates/registro.html
    }

    @GetMapping("/")
    public String index() {
    return "index";
    }

    @GetMapping("/citas_paciente")
    public String citasPaciente() {
    return "citas_paciente";
    }

    @GetMapping("/buscar_especialista")
    public String buscarEspecialista() {
    return "buscar_especialista";
    }

    @GetMapping("/historia_clinica_paciente")
    public String historiaClinicaPaciente() {
    return "historia_clinica_paciente";
    }

    @GetMapping("/perfil_paciente")
    public String perfilPaciente() {
    return "perfil_paciente";
    }

    @GetMapping("/configuracion_paciente")
    public String configuracionPaciente() {
    return "configuracion_paciente";
    }

    @GetMapping("/citas")
    public String citas() {
    return "citas";
    }

    @GetMapping("/agendar_cita")
    public String agendarCita() {
    return "agendar_cita";
    }

    @GetMapping("/dashboard_medico")
    public String dashboardMedico() {
    return "dashboard_medico";
    }

    @GetMapping("/citas_medico")
    public String citasMedico() {
    return "citas_medico";
    }

    @GetMapping("/pacientes_medico")
    public String pacientesMedico() {
    return "pacientes_medico";
    }

    @GetMapping("/historias_clinicas_medico")
    public String historiasClinicasMedico() {
    return "historias_clinicas_medico";
    }

    @GetMapping("/perfil_medico")
    public String perfilMedico() {
    return "perfil_medico";
    } 

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";             // abre templates/dashboard.html
    }

    @GetMapping("/usuarios")
    public String usuarios() {
    return "usuarios";
    }

    @GetMapping("/pacientes")
    public String pacientes() {
    return "pacientes";
    }

    @GetMapping("/especialistas")
    public String especialistas() {
    return "especialistas";
    }

    @GetMapping("/especialidades")
    public String especialidades() {
    return "especialidades";
    }

    @GetMapping("/historia_clinica")
    public String historiaClinica() {
    return "historia_clinica";
    }

    @GetMapping("/configuracion")
    public String configuracion() {
    return "configuracion";
    }

    @GetMapping("/dashboard_paciente")
    public String dashboardPaciente() {
        return "dashboard_paciente";    // abre templates/dashboard_paciente.html
    }

    @GetMapping("/prueba")
    public String prueba() {
        return "prueba";
    }

    @GetMapping("/prueba_paciente")
    public String pruebaPaciente() {
        return "prueba_paciente";
    }
}
