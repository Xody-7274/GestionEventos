package com.ipn.mx.evento.service;

import com.ipn.mx.evento.domain.Evento;
import com.ipn.mx.evento.dto.CreateOrUpdateEventoDTO;
import com.ipn.mx.evento.dto.EventoDTO;
import com.ipn.mx.evento.mapper.EventoMapper;
import com.ipn.mx.evento.repository.EventoRepository;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Chunk;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Stream;

@Service
public class EventoServiceImpl implements EventoService {
    @Autowired
    private EventoRepository eventoRepository;

    @Override
    @Transactional(readOnly = true)
    public List<EventoDTO> findAll() {
        return EventoMapper.convertirAListaDTO(eventoRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public EventoDTO findById(Long id) {
        return eventoRepository.findById(id)
                .map(EventoMapper::convertirADTO)
                .orElseThrow(() -> new EntityNotFoundException(
                        "El evento " + id + " no existe en la base de datos"));
    }

    @Override
    @Transactional
    public EventoDTO save(CreateOrUpdateEventoDTO dto) {
        Evento evento = EventoMapper.convertirEntity(dto);
        return EventoMapper.convertirADTO(eventoRepository.save(evento));
    }

    @Override
    @Transactional
    public EventoDTO update(CreateOrUpdateEventoDTO dto, Long id) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Error al actualizar: el id " + id + " no se encuentra en la base de datos"));
        EventoMapper.actualizarAPartirDeDTO(dto, evento);
        return EventoMapper.convertirADTO(eventoRepository.save(evento));
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Evento evento = eventoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "El evento con id " + id + " no fue encontrado"));
        eventoRepository.delete(evento);
    }

    @Override
    public ByteArrayInputStream generarReporte(List<EventoDTO> listaDeEventos) {
        Document documento = new Document();
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            PdfWriter.getInstance(documento, salida);
            documento.open();

            Font tipoLetra = FontFactory.getFont(FontFactory.COURIER, 14, BaseColor.BLUE);
            Paragraph parrafo = new Paragraph("Lista de Eventos", tipoLetra);
            parrafo.setAlignment(Element.ALIGN_CENTER);
            documento.add(parrafo);
            documento.add(Chunk.NEWLINE);

            Font letraTexto = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
            Font letraEncabezado = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, BaseColor.RED);

            PdfPTable tabla = new PdfPTable(4);
            tabla.setWidthPercentage(100);

            Stream.of("Clave del Evento", "Nombre del Evento",
                            "Descripción del Evento", "Fecha del Evento")
                    .forEach(titulo -> {
                        PdfPCell encabezado = new PdfPCell(new Phrase(titulo, letraEncabezado));
                        encabezado.setVerticalAlignment(Element.ALIGN_MIDDLE);
                        encabezado.setHorizontalAlignment(Element.ALIGN_CENTER);
                        encabezado.setBackgroundColor(BaseColor.LIGHT_GRAY);
                        encabezado.setBorderWidth(1);
                        tabla.addCell(encabezado);
                    });

            for (EventoDTO e : listaDeEventos) {
                tabla.addCell(crearCelda(String.valueOf(e.idEvento()), letraTexto));
                tabla.addCell(crearCelda(e.nombreEvento(), letraTexto));
                tabla.addCell(crearCelda(e.descripcionEvento(), letraTexto));
                tabla.addCell(crearCelda(String.valueOf(e.fechaCreacion()), letraTexto));
            }

            documento.add(tabla);
            documento.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("No se pudo generar el reporte PDF", e);
        }
        return new ByteArrayInputStream(salida.toByteArray());
    }

    private PdfPCell crearCelda(String texto, Font fuente) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setPadding(1);
        celda.setVerticalAlignment(Element.ALIGN_MIDDLE);
        celda.setHorizontalAlignment(Element.ALIGN_CENTER);
        return celda;
    }
}
