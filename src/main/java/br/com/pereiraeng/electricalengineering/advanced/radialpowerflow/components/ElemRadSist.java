package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;

import br.com.pereiraeng.math.Complex;
import br.com.pereiraeng.math.Scale2DiOff;
import br.com.pereiraeng.swing.interfaces.Click;
import br.com.pereiraeng.swing.interfaces.DesG;
import br.com.pereiraeng.swing.interfaces.Selec;
import br.com.pereiraeng.xml.XMLserializable;

/**
 * Classe dos objetos que representam um elemento genérico do sistema a ser
 * simulado
 * 
 * @author Philipe Pereira
 * 
 */
public abstract class ElemRadSist implements DesG, Selec, Click, XMLserializable {

	public static final int GRID = 70;

	protected String name;

	protected int pos;

	/**
	 * Tensão e corrente na entrada do equipamento
	 */
	protected Complex[] viIn;

	public void setName(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	/**
	 * Função que retorna a matriz complexa que relaciona os valores de tensão e
	 * corrente na entrada de um elemento com os valores de tensão e corrente na
	 * saída (tomando-se o sentido do fluxo de potência como referência de entrada e
	 * saída).
	 * 
	 * A função recebe como argumentos as possíveis grandezas necessárias ao cálculo
	 * (frequência do sistema e valores de base).
	 * 
	 * @param f      frequência do sistem em Hertz
	 * @param sb     potência de base, em VAr
	 * @param vbzbib vetor com:
	 *               <ol start="0">
	 *               <li>tensão de base, em V;</i>
	 *               <li>impedância de base, em Ohms;</i>
	 *               <li>corrente de base, em A.</i>
	 *               </ol>
	 * @return matriz complexa, em p.u.
	 */
	public abstract Complex[][] getMatrix(double f, double sb, double[] vbzbib);

	/**
	 * Função que estabelece o fasor de tensão e de corrente na entrada do
	 * equipamento
	 * 
	 * @param viIn vetor com duas posições, sendo que a primeira traz o número
	 *             complexo que representa o fasor de tensão e a segunda com aquele
	 *             que representa a corrente, ambos na entrada do equipamento
	 */
	public void setViIn(Complex[] viIn) {
		this.viIn = viIn;
	}

	/**
	 * Função que retorna o fasor de tensão e de corrente na entrada do equipamento
	 * 
	 * @return vetor com duas posições, sendo que a primeira traz o número complexo
	 *         que representa o fasor de tensão e a segunda com aquele que
	 *         representa a corrente, ambos na entrada do equipamento
	 */
	public Complex[] getViIn() {
		return viIn;
	}

	// ---------- DRAWING, SELECTION E POSITIONNING -----------

	protected transient boolean selected;

	protected Scale2DiOff grade;

	@Override
	public void setSelected(boolean on) {
		this.selected = on;
	}

	@Override
	public boolean isSelected() {
		return this.selected;
	}

	@Override
	public void drawObject(Graphics2D g) {
		g.drawString(toString(), this.pos * this.grade.getWidth() + 2, 10);
	}

	@Override
	public void drawSelection(Graphics2D g) {
		g.setColor(Color.RED);
		g.drawRect(this.pos * this.grade.getWidth(), 0, this.grade.getWidth() - 1, this.grade.getHeight() - 1);
		g.setColor(Color.BLACK);
	}

	@Override
	public Area getClickableArea() {
		return new Area(new Rectangle2D.Float(this.pos * this.grade.getWidth(), 0, this.grade.getWidth(),
				this.grade.getHeight()));
	}

	@Override
	public void setDrawable(boolean drawable) {
	}

	@Override
	public boolean isDrawable() {
		return true;
	}

	@Override
	public boolean isOn(int x, int y) {
		return getClickableArea().contains(x, y);
	}

	@Override
	public void setGrade(Scale2DiOff grade) {
		this.grade = grade;
	}

	@Override
	public void setPosition(int x, int y) {
		this.pos = x;
	}

	@Override
	public int getX() {
		return this.pos;
	}

	@Override
	public int getY() {
		return -1;
	}

	@Override
	public Point getLocation() {
		return new Point(getX(), getY());
	}
}