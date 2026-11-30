package com.mycompany.helpdeskk;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Paint;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Map;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.block.BlockBorder;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.CategoryDataset;

/** Visual padrao (cores e fontes) dos graficos do Dashboard. */
public class EstiloGrafico {

    private static final Font TITULO = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font TEXTO = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Color CINZA = new Color(90, 90, 90);
    private static final Color GRADE = new Color(225, 225, 225);

    private static final Map<String, Color> CORES = new HashMap<>();

    static {
        CORES.put("ABERTO", new Color(41, 98, 255));
        CORES.put("EM ATENDIMENTO", new Color(255, 160, 0));
        CORES.put("ENCERRADO", new Color(46, 160, 67));
        CORES.put("CANCELADO", new Color(220, 53, 69));
        CORES.put("ARQUIVADO", new Color(120, 130, 150));
        CORES.put("BAIXA", new Color(46, 160, 67));
        CORES.put("MEDIA", new Color(255, 160, 0));
        CORES.put("ALTA", new Color(220, 53, 69));
    }

    static Color cor(Comparable<?> chave) {
        Color c = CORES.get(String.valueOf(chave));
        return c != null ? c : new Color(120, 130, 150);
    }

    private static void base(JFreeChart g) {
        g.setBackgroundPaint(Color.WHITE);
        g.setBorderVisible(false);
        g.setAntiAlias(true);
        g.setTextAntiAlias(true);
        g.getTitle().setFont(TITULO);
        g.getTitle().setPaint(new Color(0, 0, 102));
        if (g.getLegend() != null) {
            g.getLegend().setFrame(BlockBorder.NONE);
            g.getLegend().setItemFont(TEXTO);
            g.getLegend().setBackgroundPaint(Color.WHITE);
        }
    }

    /** Pizza: cores por status, sem sombra/contorno, rotulo com valor e percentual. */
    public static void pizza(JFreeChart g, Iterable<? extends Comparable<?>> chaves) {
        base(g);
        PiePlot plot = (PiePlot) g.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setSectionOutlinesVisible(false);
        plot.setLabelFont(TEXTO);
        plot.setLabelPaint(CINZA);
        plot.setLabelBackgroundPaint(null);
        plot.setLabelOutlinePaint(null);
        plot.setLabelShadowPaint(null);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator(
                "{1} ({2})", NumberFormat.getIntegerInstance(), new DecimalFormat("0%")));
        plot.setNoDataMessage("Sem chamados");
        plot.setInteriorGap(0.04);
        for (Comparable<?> k : chaves) {
            plot.setSectionPaint(k, cor(k));
        }
    }

    /** Barras: uma cor por prioridade, valores sobre as barras, eixo com numeros inteiros. */
    public static void barras(JFreeChart g) {
        base(g);
        CategoryPlot plot = g.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(GRADE);
        plot.setRangeGridlineStroke(new BasicStroke(1f));
        plot.setNoDataMessage("Sem chamados");

        CategoryAxis x = plot.getDomainAxis();
        x.setTickLabelFont(TEXTO);
        x.setLabelFont(TEXTO);
        x.setAxisLineVisible(false);
        NumberAxis y = (NumberAxis) plot.getRangeAxis();
        y.setTickLabelFont(TEXTO);
        y.setLabelFont(TEXTO);
        y.setStandardTickUnits(NumberAxis.createIntegerTickUnits());
        y.setAxisLineVisible(false);
        y.setUpperMargin(0.15);

        final CategoryDataset dados = plot.getDataset();
        BarRenderer r = new BarRenderer() {
            @Override
            public Paint getItemPaint(int linha, int coluna) {
                return cor(dados.getColumnKey(coluna));
            }
        };
        r.setBarPainter(new StandardBarPainter());   // cor lisa, sem degrade
        r.setShadowVisible(false);
        r.setDrawBarOutline(false);
        r.setMaximumBarWidth(0.18);
        r.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator());
        r.setDefaultItemLabelsVisible(true);
        r.setDefaultItemLabelFont(new Font("Segoe UI", Font.BOLD, 13));
        plot.setRenderer(r);
    }
}
