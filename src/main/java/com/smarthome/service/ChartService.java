package com.smarthome.service;

import com.smarthome.entity.Device;
import com.smarthome.entity.DeviceReading;
import com.smarthome.entity.Room;
import com.smarthome.exception.NotFoundException;
import com.smarthome.repository.DeviceReadingRepository;
import com.smarthome.repository.DeviceRepository;
import com.smarthome.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYStepRenderer;
import org.jfree.data.time.Millisecond;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.TimeSeriesCollection;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.BasicStroke;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

// графики потребления по устройствам, отдаются картинкой PNG
@Slf4j
@Service
@RequiredArgsConstructor
public class ChartService {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 450;
    private static final Color[] COLORS = {
            new Color(232, 87, 31), new Color(52, 101, 164), new Color(78, 154, 6),
            new Color(117, 80, 123), new Color(193, 125, 17), new Color(6, 152, 154)
    };

    private final DeviceReadingRepository readingRepository;
    private final DeviceRepository deviceRepository;
    private final RoomRepository roomRepository;

    @Transactional(readOnly = true)
    public byte[] deviceChart(Long deviceId, int hours) {
        Device device = deviceRepository.findById(deviceId)
                .orElseThrow(() -> new NotFoundException("устройство", deviceId));
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        dataset.addSeries(series(device, hours));
        log.info("Building chart for device {} for {} h", device.getId(), hours);
        return render("Мощность: " + device.getTitle() + " за " + hours + " ч", dataset);
    }

    @Transactional(readOnly = true)
    public byte[] roomChart(Long roomId, int hours) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NotFoundException("комната", roomId));
        TimeSeriesCollection dataset = new TimeSeriesCollection();
        for (Device device : room.getDevices()) {
            dataset.addSeries(series(device, hours));
        }
        log.info("Building chart for room {} for {} h", room.getId(), hours);
        return render("Комната «" + room.getLocation() + "» за " + hours + " ч", dataset);
    }

    private TimeSeries series(Device device, int hours) {
        LocalDateTime to = LocalDateTime.now();
        LocalDateTime from = to.minusHours(hours);
        TimeSeries series = new TimeSeries(device.getTitle());

        // значение на начало периода, чтобы линия не начиналась с пустоты
        readingRepository.findFirstByDeviceIdAndCreatedAtBeforeOrderByCreatedAtDesc(device.getId(), from)
                .ifPresent(r -> series.addOrUpdate(new Millisecond(toDate(from)), r.getPower()));

        List<DeviceReading> readings =
                readingRepository.findByDeviceIdAndCreatedAtBetweenOrderByCreatedAt(device.getId(), from, to);
        for (DeviceReading reading : readings) {
            series.addOrUpdate(new Millisecond(toDate(reading.getCreatedAt())), reading.getPower());
        }
        if (!series.isEmpty()) {
            Number last = series.getValue(series.getItemCount() - 1);
            series.addOrUpdate(new Millisecond(toDate(to)), last);
        }
        return series;
    }

    private byte[] render(String title, TimeSeriesCollection dataset) {
        JFreeChart chart = ChartFactory.createTimeSeriesChart(title, "Время", "Мощность, Вт", dataset, true, false, false);
        chart.setBackgroundPaint(Color.WHITE);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(new Color(248, 248, 248));
        plot.setDomainGridlinePaint(new Color(220, 220, 220));
        plot.setRangeGridlinePaint(new Color(220, 220, 220));
        XYStepRenderer renderer = new XYStepRenderer();
        for (int i = 0; i < dataset.getSeriesCount(); i++) {
            renderer.setSeriesStroke(i, new BasicStroke(2f));
            renderer.setSeriesPaint(i, COLORS[i % COLORS.length]);
        }
        plot.setRenderer(renderer);
        ((DateAxis) plot.getDomainAxis()).setDateFormatOverride(new SimpleDateFormat("dd.MM HH:mm"));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ChartUtils.writeChartAsPNG(out, chart, WIDTH, HEIGHT);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private Date toDate(LocalDateTime time) {
        return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
    }
}
