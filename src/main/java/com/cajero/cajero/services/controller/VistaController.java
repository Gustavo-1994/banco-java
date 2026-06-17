package com.cajero.cajero.services.controller;

import com.cajero.cajero.services.entity.Cliente;
import com.cajero.cajero.services.service.CajeroService;
import com.cajero.cajero.services.service.ClienteService;
import com.cajero.cajero.services.repository.TransaccionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.time.Duration;

@Controller
public class VistaController {

    private final ClienteService clienteService;
    private final CajeroService cajeroService;
    private final TransaccionRepository transaccionRepository;

    public VistaController(ClienteService clienteService,
                           CajeroService cajeroService,
                           TransaccionRepository transaccionRepository) {

        this.clienteService = clienteService;
        this.cajeroService = cajeroService;
        this.transaccionRepository = transaccionRepository;
    }

    private boolean sesionExpirada(HttpSession session) {
        LocalDateTime ultimaActividad = (LocalDateTime) session.getAttribute("ultimaActividad");

        if (ultimaActividad == null) {
            return true;
        }

        long segundos = Duration.between(ultimaActividad, LocalDateTime.now()).getSeconds();

        return segundos > 180;
    }

    private void actualizarActividad(HttpSession session) {
        session.setAttribute("ultimaActividad", LocalDateTime.now());
    }

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("mensajeBilletes", cajeroService.consultarDisponibilidadBilletes());
        return "index";
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @PostMapping("/web/login")
    public String procesarLogin(@RequestParam String documento,
                                @RequestParam String clave,
                                Model model,
                                HttpSession session) {

        String resultado = clienteService.login(documento, clave);

        if (resultado.startsWith("Bienvenido")) {
            Optional<Cliente> clienteOptional = clienteService.buscarPorDocumento(documento);

            if (clienteOptional.isPresent()) {
                Cliente cliente = clienteOptional.get();

                session.setAttribute("cliente", cliente);
                session.setAttribute("ultimaActividad", LocalDateTime.now());

                model.addAttribute("cliente", cliente);
                return "menu";
            }
        }

        model.addAttribute("error", resultado);
        return "login";
    }

    @GetMapping("/web/retiro")
    public String mostrarRetiro(HttpSession session, Model model) {

        if (sesionExpirada(session)) {
            session.invalidate();
            model.addAttribute("error", "Sesión cerrada por inactividad");
            return "login";
        }

        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente == null) {
            model.addAttribute("error", "Debe iniciar sesión");
            return "login";
        }

        actualizarActividad(session);
        model.addAttribute("documento", cliente.getDocumento());

        return "retiro";
    }

    @PostMapping("/web/procesarRetiro")
    public String procesarRetiro(@RequestParam Double monto,
                                 Model model,
                                 HttpSession session) {

        if (sesionExpirada(session)) {
            session.invalidate();
            model.addAttribute("error", "Sesión cerrada por inactividad");
            return "login";
        }

        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente == null) {
            model.addAttribute("error", "Debe iniciar sesión");
            return "login";
        }

        actualizarActividad(session);

        var resultado = cajeroService.retirar(cliente.getDocumento(), monto);

        Optional<Cliente> clienteActualizado = clienteService.buscarPorDocumento(cliente.getDocumento());
        clienteActualizado.ifPresent(c -> session.setAttribute("cliente", c));

        model.addAttribute("resultado", resultado);

        return "resultado";
    }

    @GetMapping("/web/transferencia")
    public String mostrarTransferencia(HttpSession session, Model model) {

        if (sesionExpirada(session)) {
            session.invalidate();
            model.addAttribute("error", "Sesión cerrada por inactividad");
            return "login";
        }

        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente == null) {
            model.addAttribute("error", "Debe iniciar sesión");
            return "login";
        }

        actualizarActividad(session);
        model.addAttribute("origen", cliente.getDocumento());

        return "transferencia";
    }

    @PostMapping("/web/procesarTransferencia")
    public String procesarTransferencia(@RequestParam String destino,
                                        @RequestParam Double monto,
                                        Model model,
                                        HttpSession session) {

        if (sesionExpirada(session)) {
            session.invalidate();
            model.addAttribute("error", "Sesión cerrada por inactividad");
            return "login";
        }

        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente == null) {
            model.addAttribute("error", "Debe iniciar sesión");
            return "login";
        }

        actualizarActividad(session);

        var resultado = cajeroService.transferir(cliente.getDocumento(), destino, monto);

        Optional<Cliente> clienteActualizado = clienteService.buscarPorDocumento(cliente.getDocumento());
        clienteActualizado.ifPresent(c -> session.setAttribute("cliente", c));

        model.addAttribute("resultadoTransferencia", resultado);

        return "resultadoTransferencia";
    }

    @GetMapping("/web/menu")
    public String mostrarMenu(HttpSession session, Model model) {

        if (sesionExpirada(session)) {
            session.invalidate();
            model.addAttribute("error", "Sesión cerrada por inactividad");
            return "login";
        }

        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente == null) {
            model.addAttribute("error", "Debe iniciar sesión");
            return "login";
        }

        Optional<Cliente> clienteActualizado =
                clienteService.buscarPorDocumento(cliente.getDocumento());

        if (clienteActualizado.isPresent()) {
            cliente = clienteActualizado.get();
            session.setAttribute("cliente", cliente);
        }

        actualizarActividad(session);
        model.addAttribute("cliente", cliente);

        return "menu";
    }

    @GetMapping("/web/transacciones")
    public String verTransacciones(HttpSession session, Model model) {

        Cliente cliente = (Cliente) session.getAttribute("cliente");

        if (cliente == null) {
            model.addAttribute("error", "Debe iniciar sesión");
            return "login";
        }

        var lista = transaccionRepository
                .findByClienteOrigenIdOrClienteDestinoId(
                        cliente.getId(),
                        cliente.getId());

        model.addAttribute("transacciones", lista);

        return "transacciones";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();

        return "redirect:/";
    }
}