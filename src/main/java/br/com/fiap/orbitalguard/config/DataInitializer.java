package br.com.fiap.orbitalguard.config;

import br.com.fiap.orbitalguard.model.Agencia;
import br.com.fiap.orbitalguard.model.Alerta;
import br.com.fiap.orbitalguard.model.AlertaClimatico;
import br.com.fiap.orbitalguard.model.AlertaDesastre;
import br.com.fiap.orbitalguard.model.Bioma;
import br.com.fiap.orbitalguard.model.CanalNotificacao;
import br.com.fiap.orbitalguard.model.Coordenada;
import br.com.fiap.orbitalguard.model.DadoClimatico;
import br.com.fiap.orbitalguard.model.MonitoramentoRegiao;
import br.com.fiap.orbitalguard.model.NivelAlerta;
import br.com.fiap.orbitalguard.model.Notificacao;
import br.com.fiap.orbitalguard.model.PerfilUsuario;
import br.com.fiap.orbitalguard.model.Regiao;
import br.com.fiap.orbitalguard.model.Role;
import br.com.fiap.orbitalguard.model.Satelite;
import br.com.fiap.orbitalguard.model.SensorIot;
import br.com.fiap.orbitalguard.model.TipoAlerta;
import br.com.fiap.orbitalguard.model.Usuario;
import br.com.fiap.orbitalguard.repository.AlertaRepository;
import br.com.fiap.orbitalguard.repository.DadoClimaticoRepository;
import br.com.fiap.orbitalguard.repository.MonitoramentoRegiaoRepository;
import br.com.fiap.orbitalguard.repository.NotificacaoRepository;
import br.com.fiap.orbitalguard.repository.RegiaoRepository;
import br.com.fiap.orbitalguard.repository.SateliteRepository;
import br.com.fiap.orbitalguard.repository.SensorIotRepository;
import br.com.fiap.orbitalguard.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(UsuarioRepository usuarioRepository,
                               RegiaoRepository regiaoRepository,
                               SateliteRepository sateliteRepository,
                               SensorIotRepository sensorRepository,
                               DadoClimaticoRepository dadoRepository,
                               AlertaRepository alertaRepository,
                               NotificacaoRepository notificacaoRepository,
                               MonitoramentoRegiaoRepository monitoramentoRepository,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                usuarioRepository.save(new Usuario("admin", passwordEncoder.encode("admin123"), Role.ADMIN,
                        "Administrador OrbitalGuard", "admin@orbitalguard.com", PerfilUsuario.ADMIN));
                usuarioRepository.save(new Usuario("user", passwordEncoder.encode("user123"), Role.USER,
                        "Usuário Demonstração", "user@orbitalguard.com", PerfilUsuario.AGRICULTOR));
            }

            if (regiaoRepository.count() > 0) {
                return;
            }

            // --- Satélites ---
            Satelite landsat = sateliteRepository.save(new Satelite("Landsat-9", Agencia.NASA, "LEO", 705.0, LocalDate.of(2021, 9, 27)));
            Satelite sentinel = sateliteRepository.save(new Satelite("Sentinel-2A", Agencia.ESA, "LEO", 786.0, LocalDate.of(2015, 6, 23)));
            Satelite cbers = sateliteRepository.save(new Satelite("CBERS-4A", Agencia.INPE, "LEO", 628.0, LocalDate.of(2019, 12, 20)));
            Satelite goes = sateliteRepository.save(new Satelite("GOES-16", Agencia.NOAA, "GEO", 35786.0, LocalDate.of(2016, 11, 19)));

            // --- Regiões ---
            Regiao itajai = regiaoRepository.save(new Regiao("Vale do Itajaí", "SC", Bioma.MATA_ATLANTICA,
                    new BigDecimal("15500.00"), new Coordenada(-27.0954, -49.0731)));
            Regiao pantanal = regiaoRepository.save(new Regiao("Pantanal Norte", "MT", Bioma.PANTANAL,
                    new BigDecimal("95000.00"), new Coordenada(-16.3500, -56.7500)));
            Regiao sertao = regiaoRepository.save(new Regiao("Sertão Central", "CE", Bioma.CAATINGA,
                    new BigDecimal("32000.00"), new Coordenada(-5.1894, -39.2930)));
            Regiao amazonia = regiaoRepository.save(new Regiao("Sul do Amazonas", "AM", Bioma.AMAZONIA,
                    new BigDecimal("180000.00"), new Coordenada(-7.5000, -63.0000)));

            // --- Sensores IoT ---
            SensorIot sensorItajai = sensorRepository.save(new SensorIot("ESP32-OG-001", "Estação Blumenau",
                    new Coordenada(-26.9194, -49.0661), itajai));
            SensorIot sensorPantanal = sensorRepository.save(new SensorIot("ESP32-OG-002", "Posto Poconé",
                    new Coordenada(-16.2569, -56.6228), pantanal));
            SensorIot sensorSertao = sensorRepository.save(new SensorIot("ESP32-OG-003", "Estação Quixadá",
                    new Coordenada(-4.9712, -39.0153), sertao));

            // --- Dados Climáticos ---
            dadoRepository.save(new DadoClimatico(new BigDecimal("28.50"), new BigDecimal("85.30"),
                    new BigDecimal("1013.20"), new BigDecimal("45.00"), LocalDateTime.now().minusHours(2), sensorItajai));
            dadoRepository.save(new DadoClimatico(new BigDecimal("34.10"), new BigDecimal("62.00"),
                    new BigDecimal("1009.80"), new BigDecimal("22.00"), LocalDateTime.now().minusHours(1), sensorPantanal));
            dadoRepository.save(new DadoClimatico(new BigDecimal("39.40"), new BigDecimal("21.50"),
                    new BigDecimal("1011.00"), new BigDecimal("15.00"), LocalDateTime.now(), sensorSertao));

            // --- Alertas (hierarquia: climático e desastre) ---
            Alerta a1 = alertaRepository.save(new AlertaClimatico(TipoAlerta.TEMPESTADE, NivelAlerta.ALTO,
                    "Chuva intensa prevista para o Vale do Itajaí nas próximas 24h",
                    LocalDateTime.now().minusHours(3), new Coordenada(-27.0954, -49.0731),
                    itajai, sentinel, new BigDecimal("27.80"), new BigDecimal("92.00")));

            Alerta a2 = alertaRepository.save(new AlertaDesastre(TipoAlerta.ENCHENTE, NivelAlerta.CRITICO,
                    "Enchente em curso em áreas ribeirinhas de Blumenau",
                    LocalDateTime.now().minusHours(1), new Coordenada(-26.9194, -49.0661),
                    itajai, goes, new BigDecimal("120.50"), 35000));

            alertaRepository.save(new AlertaClimatico(TipoAlerta.SECA, NivelAlerta.ALTO,
                    "Estiagem prolongada no Sertão Central com baixa umidade",
                    LocalDateTime.now().minusHours(5), new Coordenada(-5.1894, -39.2930),
                    sertao, landsat, new BigDecimal("39.40"), new BigDecimal("21.50")));

            alertaRepository.save(new AlertaDesastre(TipoAlerta.QUEIMADA, NivelAlerta.MEDIO,
                    "Foco de queimada detectado no Pantanal Norte",
                    LocalDateTime.now().minusHours(8), new Coordenada(-16.3500, -56.7500),
                    pantanal, cbers, new BigDecimal("4200.00"), 1200));

            // Recalcula manualmente o risco da região de Itajaí (1 alerta crítico ativo => ALTO)
            itajai.setRiscoNivel(NivelAlerta.ALTO);
            regiaoRepository.save(itajai);

            // --- Usuários de domínio ---
            Usuario agricultor = usuarioRepository.save(new Usuario("carlos.silva",
                    passwordEncoder.encode("senha123"), Role.USER,
                    "Carlos Silva", "carlos@fazenda.com", PerfilUsuario.AGRICULTOR));
            Usuario defesaCivil = usuarioRepository.save(new Usuario("defesa.sc",
                    passwordEncoder.encode("senha123"), Role.USER,
                    "Defesa Civil SC", "contato@defesacivil-sc.gov.br", PerfilUsuario.DEFESA_CIVIL));

            // --- Notificações ---
            notificacaoRepository.save(new Notificacao(
                    "Alerta ALTO de tempestade na sua região (Vale do Itajaí).",
                    CanalNotificacao.PUSH, defesaCivil, a1));
            notificacaoRepository.save(new Notificacao(
                    "ATENÇÃO: enchente CRÍTICA em curso em Blumenau. Acione o protocolo.",
                    CanalNotificacao.SMS, defesaCivil, a2));
            notificacaoRepository.save(new Notificacao(
                    "Estiagem no Sertão Central pode afetar sua safra.",
                    CanalNotificacao.EMAIL, agricultor, a1));

            // --- Monitoramentos (N:N usuário x região) ---
            monitoramentoRepository.save(new MonitoramentoRegiao(defesaCivil, itajai));
            monitoramentoRepository.save(new MonitoramentoRegiao(defesaCivil, pantanal));
            monitoramentoRepository.save(new MonitoramentoRegiao(agricultor, sertao));
        };
    }
}
