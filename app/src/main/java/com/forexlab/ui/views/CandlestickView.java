package com.forexlab.ui.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.forexlab.domain.entities.Candlestick;

import java.util.ArrayList;
import java.util.List;

/**
 * View personalizada para desenhar gráficos de candlestick (velas).
 * Recebe uma lista de {@link Candlestick} e renderiza cada vela como um retângulo
 * (corpo) com pavios (linhas) para preço máximo e mínimo.
 * <p>
 * Cores:
 *   - Vela de alta (close >= open): verde (#22C55E)
 *   - Vela de baixa (close < open): vermelho (#EF4444)
 */
public class CandlestickView extends View {

    private Paint candlePaint;
    private Paint wickPaint;
    private Paint textPaint;
    private Paint gridPaint;

    private int bullishColor = Color.parseColor("#22C55E"); // verde
    private int bearishColor = Color.parseColor("#EF4444"); // vermelho
    private int gridColor = Color.parseColor("#334155");
    private int textColor = Color.parseColor("#94A3B8");

    private List<Candlestick> candles = new ArrayList<>();
    private int candleWidth = 12;
    private int candleSpacing = 6;

    private float minPrice = 0f;
    private float maxPrice = 0f;

    public CandlestickView(Context context) {
        super(context);
        try {
            init();
        } catch (Exception e) {
            // Ignora erros de inicialização para não crashar a app
        }
    }

    public CandlestickView(Context context, AttributeSet attrs) {
        super(context, attrs);
        try {
            init();
        } catch (Exception e) {
            // Ignora erros de inicialização para não crashar a app
        }
    }

    public CandlestickView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        try {
            init();
        } catch (Exception e) {
            // Ignora erros de inicialização para não crashar a app
        }
    }

    private void init() {
        candlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        candlePaint.setStyle(Paint.Style.FILL);

        wickPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        wickPaint.setStyle(Paint.Style.STROKE);
        wickPaint.setStrokeWidth(2f);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(textColor);
        textPaint.setTextSize(14f);
        textPaint.setTextAlign(Paint.Align.LEFT);

        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(gridColor);
        gridPaint.setStrokeWidth(1f);
        gridPaint.setStyle(Paint.Style.STROKE);
    }

    /**
     * Define a lista de candles a serem exibidos.
     *
     * @param candles lista de candlesticks
     */
    public void setCandles(List<Candlestick> candles) {
        this.candles = candles != null ? candles : new ArrayList<>();
        calculatePriceRange();
        invalidate();
    }

    /**
     * Adiciona um único candle à lista existente.
     *
     * @param candle candlestick a adicionar
     */
    public void addCandle(Candlestick candle) {
        if (candle != null) {
            this.candles.add(candle);
            calculatePriceRange();
            invalidate();
        }
    }

    /**
     * Limpa todos os candles.
     */
    public void clearCandles() {
        candles.clear();
        minPrice = 0f;
        maxPrice = 0f;
        invalidate();
    }

    private void calculatePriceRange() {
        if (candles.isEmpty()) {
            minPrice = 0f;
            maxPrice = 0f;
            return;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE; // Float.MIN_VALUE é o menor positivo, não o mais negativo
        for (Candlestick c : candles) {
            if ((float) c.getLowPrice() < min) min = (float) c.getLowPrice();
            if ((float) c.getHighPrice() > max) max = (float) c.getHighPrice();
        }
        minPrice = min;
        maxPrice = max;

        // Adicionar margem de 10% para não tocar as bordas
        float range = max - min;
        minPrice -= range * 0.1f;
        maxPrice += range * 0.1f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (candles.isEmpty()) {
            drawPlaceholder(canvas);
            return;
        }

        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        // Desenhar grid horizontal
        drawGrid(canvas, width, height);

        // Calcular escala de preço
        float priceRange = maxPrice - minPrice;
        if (priceRange <= 0) {
            return;
        }

        // Calcular largura total disponível para candles
        int totalCandleWidth = candleWidth + candleSpacing;
        int availableWidth = width - getPaddingLeft() - getPaddingRight();
        int maxCandles = availableWidth / totalCandleWidth;

        // Desenhar apenas os candles que cabem (do mais recente para o mais antigo)
        int startIdx = Math.max(0, candles.size() - maxCandles);

        for (int i = startIdx; i < candles.size(); i++) {
            Candlestick c = candles.get(i);
            drawCandle(canvas, c, i - startIdx, width, height, priceRange);
        }

        // Desenhar rótulos de preço
        drawPriceLabels(canvas, height, priceRange);
    }

    private void drawPlaceholder(Canvas canvas) {
        int width = getWidth();
        int height = getHeight();
        String text = "Sem dados de candle";
        float textWidth = textPaint.measureText(text);
        canvas.drawText(text, (width - textWidth) / 2f, height / 2f, textPaint);
    }

    private void drawGrid(Canvas canvas, int width, int height) {
        int numLines = 5;
        for (int i = 0; i <= numLines; i++) {
            float y = height - getPaddingBottom() - (i * (height - getPaddingTop() - getPaddingBottom()) / numLines);
            canvas.drawLine(getPaddingLeft(), y, width - getPaddingRight(), y, gridPaint);
        }
    }

    private void drawCandle(Canvas canvas, Candlestick c, int index, int width, int height, float priceRange) {
        int totalCandleWidth = candleWidth + candleSpacing;
        int centerX = getPaddingLeft() + index * totalCandleWidth + candleWidth / 2;
        int leftX = centerX - candleWidth / 2;
        int rightX = centerX + candleWidth / 2;

        // Mapear preços para coordenadas Y
        // Y = 0 é o topo, Y = height é o fundo
        float plotHeight = height - getPaddingTop() - getPaddingBottom();

        float topY = getPaddingTop() + plotHeight * (maxPrice - (float) c.getHighPrice()) / priceRange;
        float bottomY = getPaddingTop() + plotHeight * (maxPrice - (float) c.getLowPrice()) / priceRange;
        float openY = getPaddingTop() + plotHeight * (maxPrice - (float) c.getOpenPrice()) / priceRange;
        float closeY = getPaddingTop() + plotHeight * (maxPrice - (float) c.getClosePrice()) / priceRange;

        // Determinar cor da vela
        int color = c.isBullish() ? bullishColor : bearishColor;

        // Desenhar pavio (linha de high a low)
        wickPaint.setColor(color);
        canvas.drawLine(centerX, topY, centerX, bottomY, wickPaint);

        // Desenhar corpo (retângulo de open a close)
        candlePaint.setColor(color);
        float bodyTop = Math.min(openY, closeY);
        float bodyBottom = Math.max(openY, closeY);
        float bodyHeight = bodyBottom - bodyTop;

        // Se o corpo for muito fino, desenhar uma linha
        if (bodyHeight < 1f) {
            canvas.drawLine(leftX, (openY + closeY) / 2f, rightX, (openY + closeY) / 2f, wickPaint);
        } else {
            canvas.drawRect(leftX, bodyTop, rightX, bodyBottom, candlePaint);
        }
    }

    private void drawPriceLabels(Canvas canvas, int height, float priceRange) {
        int numLabels = 5;
        float plotHeight = height - getPaddingTop() - getPaddingBottom();
        for (int i = 0; i <= numLabels; i++) {
            float price = minPrice + (priceRange * i / numLabels);
            float y = getPaddingTop() + plotHeight * (maxPrice - price) / priceRange;
            String label = String.format("%.5f", price);
            canvas.drawText(label, 4f, y, textPaint);
        }
    }

    // --- Configuradores ---

    public void setBullishColor(int color) {
        this.bullishColor = color;
    }

    public void setBearishColor(int color) {
        this.bearishColor = color;
    }

    public void setCandleWidth(int width) {
        this.candleWidth = width;
    }

    public void setCandleSpacing(int spacing) {
        this.candleSpacing = spacing;
    }
}
