package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.awt.Graphics2D;
import java.util.Locale;

import br.com.pereiraeng.core.Orientation;
import br.com.pereiraeng.electricalcircuit.CircuitDrawer;
import br.com.pereiraeng.math.Complex;

/**
 * Classe dos objetos que representam compensadores de reativos (bancos de
 * capacitores ou reativos, em série ou em derivação)
 * 
 * @author Philipe PEREIRA
 *
 */
public class RaCp extends ElemRadSist {

	/**
	 * se <code>true</code>, o compensador é um capacitor, senão é um reator
	 */
	private boolean capacitor;

	/**
	 * se <code>true</code>, o compensador está conectado em derivação (shunt) senão
	 * ele está conectado em série
	 */
	private boolean shunt;

	/**
	 * valor da potência reativa consumida ou produzida pelo compensador, em VAr
	 */
	private double value;

	/**
	 * se <code>true</code> o conpensador está ligado, senão desligado
	 */
	private boolean active;

	/**
	 * Construtor do objeto que representa um compensador de reativos
	 * 
	 * @param capacitor se <code>true</code>, o compensador é um capacitor, senão é
	 *                  um reator
	 * @param shunt     se <code>true</code>, o compensador está conectado em
	 *                  derivação (shunt) se não ele está conectado em série
	 * @param value     valor da potência reativa consumida ou produzida pelo
	 *                  compensador, em VAr
	 */
	public RaCp(boolean capacitor, boolean shunt, double value) {
		this.capacitor = capacitor;
		this.shunt = shunt;

		this.value = value;

		this.active = true;
	}

	// -------------------- GETTER N' SETTER --------------------

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	/**
	 * Função que retorna o módulo da potência reativa nominal do compensador de
	 * reativos
	 * 
	 * @return valor da potência reativa consumida ou produzida pelo compensador, em
	 *         VAr
	 */
	public double getValue() {
		return value;
	}

	/**
	 * Função que estabelece o valor da potência reativa nominal do compensador de
	 * reativos
	 * 
	 * @param value valor da potência reativa consumida ou produzida pelo
	 *              compensador, em VAr
	 */
	public void setValue(double value) {
		this.value = value;
	}

	@Override
	public String toString() {
		return capacitor ? "Capacitor" : "Reator";
	}

	// ------------------------- CALCULATIONS -------------------------

	/**
	 * Função que calcula, a partir dos dados de potência reativa nominal do
	 * compensador de reativos e dos valores de base do circuito, os valores ou da
	 * capacitância ou da indutância
	 * 
	 * @param w  pulsação angular, em radianos por segundo
	 * @param vb tensão de base, em V
	 * @param ib corrente de base, em A
	 * @return capacitância em Faraday ou indutância em Henry
	 */
	public double getCapInd(double w, double sb, double vb, double ib) {
		if (shunt) {
			double v2 = Math.pow(vb, 2);
			if (capacitor)
				return value / (w * v2);
			else
				return v2 / (w * value);
		} else {
			double i2 = Math.pow(ib, 2);
			if (capacitor)
				return i2 / (w * value);
			else
				return value / (w * i2);
		}
	}

	@Override
	public Complex[][] getMatrix(double f, double sb, double[] vbzbib) {
		Complex[][] out = new Complex[][] { { new Complex(1., 0.), null }, { null, new Complex(1., 0.) } };

		// pulsação angular
		double w = 2 * Math.PI * f;

		// indutância no caso do indutor, admitância no caso do capacitor
		double zy = getCapInd(w, sb, vbzbib[0], vbzbib[2]) * w;

		if (active) {
			if (shunt) {
				out[0][1] = new Complex();
				if (capacitor) {
					// capacitor shunt
					out[1][0] = new Complex(0, -zy * vbzbib[1]);
				} else {
					// indutor shunt
					out[1][0] = new Complex(0, vbzbib[1] / zy);
				}
			} else {
				out[1][0] = new Complex();
				if (capacitor) {
					// capacitor série
					out[0][1] = new Complex(0, 1 / (zy * vbzbib[1]));
				} else {
					// indutor série
					out[0][1] = new Complex(0, -zy / vbzbib[1]);
				}
			}
		} else {
			out[0][1] = new Complex(0., 0.);
			out[1][0] = new Complex(0., 0.);
		}

		return out;
	}

	// ------------------------- DRAWER -------------------------

	@Override
	public void drawObject(Graphics2D g) {
		super.drawObject(g);

		int x0 = super.pos * super.grade.getWidth();

		if (shunt) {
			// conector
			g.drawLine(x0, (int) (super.grade.getHeight() * .4f), x0 + super.grade.getWidth(),
					(int) (super.grade.getHeight() * .4f));

			if (capacitor) {
				// capacitor shunt
				CircuitDrawer.drawCapacitor(x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .4f),
						Orientation.VERTICAL, null, Double.NaN, g);
			} else {
				// indutor shunt
				CircuitDrawer.drawIndutor(x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .4f),
						Orientation.VERTICAL, null, Double.NaN, g);
			}
		} else {
			// conector
			g.drawLine(x0, (int) (super.grade.getHeight() * .4f), x0 + super.grade.getWidth() / 2 - 25,
					(int) (super.grade.getHeight() * .4f));
			g.drawLine(x0 + super.grade.getWidth() / 2 + 25, (int) (super.grade.getHeight() * .4f),
					x0 + super.grade.getWidth(), (int) (super.grade.getHeight() * .4f));

			if (capacitor) {
				// capacitor série

				// placas paralelas
				CircuitDrawer.drawCapacitor(x0 + super.grade.getWidth() / 2 - 25, (int) (super.grade.getHeight() * .4f),
						Orientation.HORIZONTAL, null, Double.NaN, g);
			} else {
				// indutor série

				// conector
				CircuitDrawer.drawIndutor(x0 + super.grade.getWidth() / 2 - 25, (int) (super.grade.getHeight() * .4f),
						Orientation.HORIZONTAL, null, Double.NaN, g);
			}
		}
	}

	// ------------------------- XML -------------------------

	@Override
	public String getXML() {
		return String.format(Locale.US, "<cre name=\"%s\" type=\"%c\" conn=\"%s\" q=\"%g\" act=\"%c\"/>",
				super.name != null ? super.name : "", this.capacitor ? 'C' : 'L', this.shunt ? "sh" : "sr", this.value,
				this.active ? 'Y' : 'N');
	}
}