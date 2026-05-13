package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.awt.Graphics2D;
import java.util.Locale;

import br.com.pereiraeng.math.Complex;

/**
 * Classe dos objetos que representam um gerador de tensão ideal, que no sistema
 * representará o barramento infinito (i.e., um ponto do sistema onde a tensão
 * se mantém constante num dado valor e que pode valor potências ativa e reativa
 * infinitas)
 * 
 * @author Philipe PEREIRA
 *
 */
public class Genr extends ElemRadSist {

	/**
	 * Nível de tensão tomado como base
	 */
	private double vBar;

	/**
	 * Frequência da rede
	 */
	private double f;

	/**
	 * Potência de base
	 */
	private double sb;

	/**
	 * Tensao valor da tensão na saída do gerador, em pu
	 */
	private double tensao;

	/**
	 * Construtor do objeto que representa uma fonte de tensão alternada senoidal
	 * ideal
	 * 
	 * @param tensao tensao valor da tensão na saída do gerador, em pu
	 * @param vBar   tensão no barramento infinito
	 * @param f      frequência do sistema, em Hz
	 * @param sb     Potência de base, em Volts-Ampères
	 */
	public Genr(double tensao, double vBar, double f, double sb) {
		this.tensao = tensao;
		this.vBar = vBar;
		this.f = f;
		this.sb = sb;
	}

	// ------------------------- GETTERS N' SETTERS -------------------------

	/**
	 * Função que retorna a tensão na saída no gerador
	 * 
	 * @return valor da tensão na saída do gerador, em pu
	 */
	public double getTensao() {
		return tensao;
	}

	/**
	 * 
	 * @param tensao valor da tensão na saída do gerador, em pu
	 */
	public void setTensao(double tensao) {
		this.tensao = tensao;
	}

	public double getvBar() {
		return vBar;
	}

	public void setvBar(double vBar) {
		this.vBar = vBar;
	}

	public double getF() {
		return f;
	}

	public void setF(double f) {
		this.f = f;
	}

	public double getSb() {
		return sb;
	}

	public void setSb(double sb) {
		this.sb = sb;
	}

	@Override
	public String toString() {
		return "Barr. infinito";
	}

	// ------------------------- CALCULATIONS -------------------------

	@Override
	public Complex[][] getMatrix(double f, double sb, double[] vbzbib) {
		return null;
	}

	// ------------------------- DRAWER -------------------------

	@Override
	public void drawObject(Graphics2D g) {
		super.drawObject(g);

		int x0 = super.pos * super.grade.getWidth();

		// círculo com o til dentro
		g.drawOval(x0 + super.grade.getWidth() / 4, (int) (super.grade.getHeight() * .4f) - super.grade.getHeight() / 4,
				super.grade.getWidth() / 2, super.grade.getHeight() / 2);

		g.drawArc(x0 + super.grade.getWidth() / 2 - super.grade.getWidth() / 5,
				(int) (super.grade.getHeight() * .4f) - super.grade.getHeight() / 10, super.grade.getWidth() / 5,
				super.grade.getHeight() / 5, 0, 180);
		g.drawArc(x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .4f) - super.grade.getHeight() / 10,
				super.grade.getWidth() / 5, super.grade.getHeight() / 5, 0, -180);

		// conector
		g.drawLine(x0 + 3 * super.grade.getWidth() / 4, (int) (super.grade.getHeight() * .4f),
				x0 + super.grade.getWidth(), (int) (super.grade.getHeight() * .4f));
	}

	// ------------------------- XML -------------------------

	@Override
	public String getXML() {
		return String.format(Locale.US, "<gen name=\"%s\" vpu=\"%g\" sb=\"%g\" f=\"%g\" v=\"%g\"/>",
				super.name != null ? super.name : "", this.tensao, this.sb, this.f, this.vBar);
	}
}