package com.bienestar.backend.bienestar.service;

import com.bienestar.backend.bienestar.model.Cliente;
import com.bienestar.backend.bienestar.repository.ClienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository repo;

    public Cliente registrar(Cliente c) {
        return repo.save(c);
    }

    public List<Cliente> listarTodos() {
        return repo.findAll();
    }

    public Cliente buscarPorId(Long id) {
        Optional<Cliente> opt = repo.findById(id);
        return opt.orElse(null);
    }

    public Cliente actualizar(Long id, Cliente datos) {
        Optional<Cliente> opt = repo.findById(id);
        if (opt.isEmpty()) {
            return null;
        }
        Cliente existente = opt.get();
        // Asume que Cliente tiene setters para los campos; ajusta según tus campos reales
        existente.setNombreCompleto(datos.getNombreCompleto());
        existente.setEmail(datos.getEmail());
        existente.setTelefono(datos.getTelefono());
        // Si tienes más campos, actualízalos aquí

        return repo.save(existente);
    }

    public boolean eliminar(Long id) {
        if (!repo.existsById(id)) {
            return false;
        }
        repo.deleteById(id);
        return true;
    }
}
