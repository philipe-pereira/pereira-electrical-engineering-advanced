package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.util.Locale;

import br.com.pereiraeng.core.ExtendedMath;
import br.com.pereiraeng.electricalcircuit.solving.CircuitCalc;
import br.com.pereiraeng.math.Complex;
import br.com.pereiraeng.math.ExtendedMathComplex;

/**
 * Classe dos objetos que representam linhas de transmissão
 * 
 * @author Philipe PEREIRA
 *
 */
public class TrLn extends ElemRadSist {

	/**
	 * resistência de sequência positiva, em &#x3A9;
	 */
	private double r1;

	/**
	 * reatância de sequência positiva, em &#x3A9;
	 */
	private double x1;

	/**
	 * susceptância da linha, em S
	 */
	private double b1;

	private static final double LENGTH_DIST = 240E3;

	/**
	 * Construtor do objeto que representa uma linha de transmissão trifásica
	 * 
	 * @param r1 resistência de sequência positiva, em &#x3A9;
	 * @param x1 reatância de sequência positiva, em &#x3A9;
	 * @param b1 susceptância da linha, em S
	 */
	public TrLn(double r1, double x1, double b1) {
		this.r1 = r1;
		this.x1 = x1;
		this.b1 = b1;
	}

	/**
	 * Construtor do objeto que representa uma linha de transmissão trifásica
	 * 
	 * @param r1 resistência de sequência positiva, em p.u. da base dada
	 * @param x1 reatância de sequência positiva, em p.u. da base dada
	 * @param b1 susceptância da linha, em VAr da base dada
	 * @param sb potência de base, em VA, na qual foram calculadas as impedâncias
	 * @param vb tensão de base, em V, na qual foram calculadas as impedâncias
	 */
	public TrLn(double r1, double x1, double b1, double sb, double vb) {
		this(r1 * CircuitCalc.calcZb(vb, sb), x1 * CircuitCalc.calcZb(vb, sb), b1 / Math.pow(vb, 2));
	}

	/**
	 * Construtor do objeto que representa uma linha de transmissão trifásica
	 * 
	 * @param length comprimento da linha, em metros
	 * @param r      resistência lineica, em &#x3A9/m
	 * @param l      indutância lineica, em H/m
	 * @param c      capacitância lineica, em F/m
	 * @param g      condutância lineica, em S/m
	 * @param mod    modelo da linha
	 *               <ol start="0">
	 *               <li>em função do comprimento (até {@link #LENGTH_DIST 240 km}
	 *               usa-se concentrados);</i>
	 *               <li>usar parâmetros concentrados;</i>
	 *               <li>usar parâmetros distribuídos;</i>
	 *               </ol>
	 */
	public TrLn(double length, double f, double r, double l, double c, double g, int mod) {
		if ((length < LENGTH_DIST && mod == 0) || mod == 1) {
			this.r1 = r * length;
			this.x1 = ExtendedMath.TWO_PI * f * l * length;
			this.b1 = ExtendedMath.TWO_PI * f * c * length;
		} else {
			Complex z = new Complex(r, ExtendedMath.TWO_PI * f * l);
			Complex y = new Complex(g, ExtendedMath.TWO_PI * f * c);

			Complex gammaLength = Complex.mult(length, Complex.sqrt(Complex.mult(z, y)));
			Complex Zl = Complex.mult(Complex.mult(length, z),
					Complex.div(ExtendedMathComplex.sinh(gammaLength), gammaLength));

			this.r1 = Zl.getRe();
			this.x1 = Zl.getIm();

			gammaLength.mult(0.5);
			Complex Yl = Complex.mult(Complex.mult(length, y),
					Complex.div(ExtendedMathComplex.tanh(gammaLength), gammaLength));
			this.b1 = Yl.getIm();
		}
	}

	// ------------------------- GETTERS N' SETTERS -------------------------

	public double getR1() {
		return r1;
	}

	public void setR1(double r1) {
		this.r1 = r1;
	}

	public double getX1() {
		return x1;
	}

	public void setX1(double x1) {
		this.x1 = x1;
	}

	public double getB1() {
		return b1;
	}

	public void setB1(double b1) {
		this.b1 = b1;
	}

	@Override
	public String toString() {
		return "LT";
	}

	// ------------------------- CALCULATIONS -------------------------

	@Override
	public Complex[][] getMatrix(double f, double sb, double[] vbzbib) {
		Complex z = new Complex(r1 / vbzbib[1], x1 / vbzbib[1]);
		Complex y = new Complex(0, b1 * vbzbib[1]);

		// zy/2+1
		Complex a = new Complex(1., 0.);
		Complex zy2 = Complex.mult(0.5, Complex.mult(z, y));
		a.sum(zy2);
		// 1+zy/4
		zy2.mult(0.5);
		zy2.sum(new Complex(1., 0.));

		// A matriz é a inversa daquela mostrada na página 94 do Stevenson (que
		// difere
		// somente pela multiplicação da diagonal secundária por -1, uma vez que
		// o
		// determinante é unitário)
		return new Complex[][] { { a, Complex.mult(-1., z) }, { Complex.mult(-1., Complex.mult(y, zy2)), a } };
	}

	public static TrLn paralell(TrLn trln1, TrLn trln2) {
		trln1.r1 = CircuitCalc.parallel(trln1.r1, trln2.r1);
		trln1.x1 = CircuitCalc.parallel(trln1.x1, trln2.x1);
		trln1.b1 = trln1.b1 + trln2.b1;
		return trln1;
	}

	// ------------------------- DRAWER -------------------------

	@Override
	public void drawObject(Graphics2D g) {
		super.drawObject(g);

		int x0 = super.pos * super.grade.getWidth();

		Stroke s = g.getStroke();

		// linha mais grossa para representar a LD
		g.setStroke(new BasicStroke(5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
		g.drawLine(x0, (int) (super.grade.getHeight() * .4f), x0 + super.grade.getWidth(),
				(int) (super.grade.getHeight() * .4f));

		g.setStroke(s);
	}

	// ------------------------- XML -------------------------

	@Override
	public String getXML() {
		return String.format(Locale.US, "<ltr name=\"%s\" r1=\"%g\" x1=\"%g\" b1=\"%g\"/>",
				super.name != null ? super.name : "", this.r1, this.x1, this.b1);
	}
}