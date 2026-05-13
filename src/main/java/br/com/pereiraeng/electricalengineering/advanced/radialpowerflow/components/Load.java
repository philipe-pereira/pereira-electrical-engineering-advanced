package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.awt.Graphics2D;
import java.util.Locale;

import br.com.pereiraeng.math.Complex;

/**
 * Classe dos objetos que representam uma carga de impedância constante do
 * sistema.
 * 
 * @author Philipe PEREIRA
 *
 */
public class Load extends ElemRadSist {

	/**
	 * potência complexa nominal da carga (em VA)
	 */
	protected Complex value;

	public Load() {
		this(new Complex(1E3, 0));
	}

	/**
	 * Construtor do objeto que representa uma carga shunt de impedância constante
	 * no sistema
	 * 
	 * @param value potência complexa nominal da carga (em VA)
	 */
	public Load(Complex value) {
		this.setCarga(value);
	}

	// ------------------------- GETTERS N' SETTERS -------------------------

	/**
	 * Função que estabelece o valor da potência complexa nominal da carga
	 * 
	 * @param value potência complexa nominal da carga, em VA
	 */
	public void setCarga(Complex value) {
		this.value = value;
	}

	/**
	 * Função que estabelece o valor da potência aparente nominal da carga
	 * 
	 * @param snon módulo da potência aparente nominal (em VA)
	 */
	public void setSnom(double snon) {
		this.value.setMod(snon);
	}

	/**
	 * Função que estabelece o valor do argumento da potência complexa nominal da
	 * carga
	 * 
	 * @param arg ângulo da potência complexa, em radianos
	 */
	public void setCosPhi(double arg) {
		this.value.setArg(arg);
	}

	/**
	 * Função que estabelece o valor da potência ativa da carga
	 * 
	 * @param p potência ativa, em W
	 */
	public void setP(double p) {
		this.value.setRe(p);
	}

	/**
	 * Função que estabelece o valor da potência reativa da carga
	 * 
	 * @param q potência reativa, em VAr
	 */
	public void setQ(double q) {
		this.value.setIm(q);
	}

	/**
	 * Função que retorna a potência aparente nominal da carga
	 * 
	 * @return potência complexa nominal da carga, em VA
	 */
	public Complex getValue() {
		if (value != null)
			return new Complex(value);
		else
			return null;
	}

	/**
	 * Função que estabelece o valor da potência complexa da carga
	 * 
	 * @param p potência ativa, em W
	 * @param q potência reativa, em VAr
	 */
	public void setCarga(double p, double q) {
		this.value = new Complex(p, q);
	}

	@Override
	public String toString() {
		return "Carga";
	}

	// ------------------------- CALCULATIONS -------------------------

	@Override
	public Complex[][] getMatrix(double f, double sb, double[] vbzbib) {
		Complex[][] out = null;
		// a matriz de uma impedância em derivação fica na
		// | 1 0| = | 1 0|
		// |-1/z 1| |-s* 1|
		// pois z = 1/s*
		if (this instanceof Load) {
			if (value == null)
				out = new Complex[][] { { new Complex(1., 0.), new Complex() },
						{ new Complex(), new Complex(1., 0.) } };
			else
				out = new Complex[][] { { new Complex(1., 0.), new Complex() },
						{ Complex.mult(-1., Complex.conj(Complex.mult(1. / sb, value))), new Complex(1., 0.) } };
		}
		return out;
	}

	// ------------------------- DRAWER -------------------------

	@Override
	public void drawObject(Graphics2D g) {
		super.drawObject(g);

		int x0 = super.pos * super.grade.getWidth();

		// se for uma carga no meio do sistema, o traço vai até a outra ponta
		g.drawLine(x0, (int) (super.grade.getHeight() * .4f),
				x0 + (this instanceof SpLd ? super.grade.getWidth() / 2 : super.grade.getWidth()),
				(int) (super.grade.getHeight() * .4f));

		if (value != null) {
			// conector
			g.drawLine(x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .4f),
					x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .6f));

			// carga
			g.drawRect(x0 + super.grade.getWidth() / 2 - (int) (super.grade.getWidth() * .05f),
					(int) (super.grade.getHeight() * .6f), (int) (super.grade.getWidth() * .1f),
					(int) (super.grade.getHeight() * .3f));
		}
	}

	// ------------------------- XML -------------------------

	@Override
	public String getXML() {
		Complex c = getValue();
		return String.format(Locale.US, "<crg name=\"%s\" mod=\"%g\" arg=\"%g\"/>",
				super.name != null ? super.name : "", c.getMod(), c.getArg());
	}
}
