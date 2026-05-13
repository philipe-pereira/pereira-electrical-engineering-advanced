package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.awt.Graphics2D;
import java.util.Locale;

import br.com.pereiraeng.electricalcircuit.solving.CircuitCalc;
import br.com.pereiraeng.math.Complex;

/**
 * Classe dos objetos que representam transformadores de potência
 * 
 * @author Philipe PEREIRA
 *
 */
public class Trfm extends ElemRadSist {

	/**
	 * tensão nominal do primário, em V
	 */
	private double v1;

	/**
	 * tensão nominal do secundário, em V
	 */
	private double v2;

	/**
	 * potência de base, em VA, na qual foram calculadas as impedâncias do
	 * transformadores
	 */
	private double snom;

	/**
	 * relação de transformação
	 */
	private double alpha;

	private double alphaMin;

	private double alphaMax;

	/**
	 * se o transformador tem comutação com carga
	 */
	private boolean ltc;

	/**
	 * impedância complexa do primário, em p.u. complexos
	 */
	private Complex z1;

	/**
	 * impedância complexa do secundário, em p.u. complexos
	 */
	private Complex z2;

	/**
	 * impedância complexa do núcleo, em p.u. complexos
	 */
	private Complex zc;

	/**
	 * Construtor do objeto que representa um transformador de força
	 * 
	 * @param v1    tensão nominal do primário, em V
	 * @param v2    tensão nominal do secundário, em V
	 * @param snom  potência de base, em VA, na qual foram calculadas as impedâncias
	 *              do transformadores
	 * @param z1    impedância complexa do primário, em p.u. complexos
	 * @param z2    impedância complexa do secundário, em p.u. complexos
	 * @param zc    impedância complexa do núcleo, em p.u. complexos
	 * @param alpha relação de transformação
	 */
	public Trfm(double v1, double v2, double snom, Complex z1, Complex z2, Complex zc, double alpha) {
		this(v1, v2, snom, z1, z2, zc, alpha, alpha);
	}

	public Trfm(double v1, double v2, double snom, Complex z1, Complex z2, Complex zc, double alphaMin,
			double alphaMax) {
		this.v1 = v1;
		this.v2 = v2;

		this.snom = snom;

		this.ltc = alphaMin != alphaMax;
		if (ltc) {
			this.alpha = 1f;
			this.alphaMin = alphaMin;
			this.alphaMax = alphaMax;
		} else {
			this.alpha = alphaMin;
			this.alphaMin = alphaMin;
			this.alphaMax = alphaMin;
		}

		this.z1 = z1;
		this.z2 = z2;
		if (zc == null)
			this.zc = Complex.INFINITY;
	}

	// ------------------------- GETTERS N' SETTERS -------------------------

	/**
	 * 
	 * @return tensão nominal do primário, em V
	 */
	public double getV1() {
		return v1;
	}

	/**
	 * 
	 * @param v1 tensão nominal do primário, em V
	 */
	public void setV1(double v1) {
		this.v1 = v1;
	}

	/**
	 * 
	 * @return tensão nominal do secundário, em V
	 */
	public double getV2() {
		return v2;
	}

	/**
	 * 
	 * @param v2 tensão nominal do secundário, em V
	 */
	public void setV2(double v2) {
		this.v2 = v2;
	}

	/**
	 * 
	 * @return potência de base, em VA, na qual foram calculadas as impedâncias do
	 *         transformadores
	 */
	public double getSnom() {
		return snom;
	}

	/**
	 * 
	 * @param snom potência de base, em VA, na qual foram calculadas as impedâncias
	 *             do transformadores
	 */
	public void setSnom(double snom) {
		this.snom = snom;
	}

	/**
	 * 
	 * @return relação de transformação
	 */
	public double getAlpha() {
		return alpha;
	}

	/**
	 * 
	 * @param alpha relação de transformação
	 */
	public void setAlpha(double alpha) {
		if (ltc) {
			if (alpha > this.alphaMax)
				this.alpha = this.alphaMax;
			else if (alpha < this.alphaMin)
				this.alpha = this.alphaMin;
			else
				this.alpha = alpha;
		} else
			this.alpha = alpha;
	}

	public double getAlphaMin() {
		return alphaMin;
	}

	public double getAlphaMax() {
		return alphaMax;
	}

	public boolean isLtc() {
		return ltc;
	}

	/**
	 * 
	 * @return impedância complexa do primário, em p.u. complexos
	 */
	public Complex getZ1() {
		return z1;
	}

	/**
	 * 
	 * @return impedância complexa do secundário, em p.u. complexos
	 */
	public Complex getZ2() {
		return z2;
	}

	/**
	 * 
	 * @return impedância complexa do núcleo, em p.u. complexos
	 */
	public Complex getZc() {
		return zc;
	}

	/**
	 * 
	 * @param r1 resistência do primário, em p.u. (na {@link #getSnom() base do
	 *           transformador})
	 */
	public void setR1(double r1) {
		z1.setRe(r1);
	}

	/**
	 * 
	 * @param r2 resistência do secundário, em p.u. (na {@link #getSnom() base do
	 *           transformador})
	 */
	public void setR2(double r2) {
		z2.setRe(r2);
	}

	/**
	 * 
	 * @param rc resistência do núcleo, em p.u. (na {@link #getSnom() base do
	 *           transformador})
	 */
	public void setRc(double rc) {
		zc.setRe(rc);
	}

	/**
	 * 
	 * @param x1 reatância do primário, em p.u. (na {@link #getSnom() base do
	 *           transformador})
	 */
	public void setX1(double x1) {
		z1.setIm(x1);
	}

	/**
	 * 
	 * @param x2 reatância do secundário, em p.u. (na {@link #getSnom() base do
	 *           transformador})
	 */
	public void setX2(double x2) {
		z2.setIm(x2);
	}

	/**
	 * 
	 * @param xc reatância do núcleo, em p.u. (na {@link #getSnom() base do
	 *           transformador})
	 */
	public void setXc(double xc) {
		zc.setIm(xc);
	}

	@Override
	public String toString() {
		return "Trafo";
	}

	// ------------------------- CALCULATIONS -------------------------

	public Complex[][] getMatrix(double f, double sb, double[] vbzbib) {
		Complex[][] out = null;
		// TODO não trata eventuais diferenças entre a potência de base do cálculo e
		// aquela em que as impedâncias do trafo é dada
		if (Complex.isInfinity(zc)) {
			// se a impedância do ferro do transformador for desprezada
			out = new Complex[][] {
					{ new Complex(alpha, 0.), Complex.sum(Complex.mult(-alpha, z1), Complex.mult(-1 / alpha, z2)) },
					{ new Complex(), new Complex(1. / alpha, 0.) } };
		} else {
			out = new Complex[][] {
					{ Complex.sum(new Complex(alpha, 0.), Complex.mult(1 / alpha, Complex.div(z2, zc))),
							Complex.sum(Complex.mult(-alpha, z1),
									Complex.mult(Complex.mult(1 / -alpha, z2),
											Complex.sum(new Complex(1, 0), Complex.div(z1, zc)))) },
					{ Complex.mult(-1 / alpha, Complex.inv(zc)),
							Complex.mult(1. / alpha, Complex.sum(new Complex(1, 0), Complex.div(z1, zc))) } };
		}
		return out;
	}

	public static Trfm paralell(Trfm trfm1, Trfm trfm2) {
		if (trfm1.alpha == trfm2.alpha) {
			if (!trfm1.zc.equals(trfm2.zc))
				System.err.println("Desprezando-se os efeitos da reatância de magnetização");
			trfm1.z1 = CircuitCalc.parallel(trfm1.z1, trfm2.z1);
			trfm1.z2 = CircuitCalc.parallel(trfm1.z2, trfm2.z2);
		} else {
			System.err.println("Paralelo de trafo tem de ter mesmo tap!");
		}
		return trfm1;
	}

	// ------------------------- DRAWER -------------------------

	@Override
	public void drawObject(Graphics2D g) {
		super.drawObject(g);

		int x0 = super.pos * super.grade.getWidth();

		// conector esquerdo e primeiro círculo
		g.drawLine(x0, (int) (super.grade.getHeight() * .4f), x0 + 10, (int) (super.grade.getHeight() * .4f));
		g.drawOval(x0 + 10, (int) (super.grade.getHeight() * .4f) - super.grade.getHeight() / 4,
				super.grade.getWidth() / 2, super.grade.getHeight() / 2);

		// conector direito e segundo círculo
		g.drawLine(x0 - 10 + super.grade.getWidth(), (int) (super.grade.getHeight() * .4f), x0 + super.grade.getWidth(),
				(int) (super.grade.getHeight() * .4f));
		g.drawOval(x0 - 10 + super.grade.getWidth() / 2,
				(int) (super.grade.getHeight() * .4f) - super.grade.getHeight() / 4, super.grade.getWidth() / 2,
				super.grade.getHeight() / 2);
	}

	// ------------------------- XML -------------------------

	@Override
	public String getXML() {
		return String.format(Locale.US,
				"<trf name=\"%s\" v2=\"%g\" sn=\"%g\" r1=\"%g\" l1=\"%g\" r2=\"%g\" l2=\"%g\" rc=\"%g\" lc=\"%g\" a=\"%g\"/>",
				super.name != null ? super.name : "", this.v2, this.snom, this.z1.getRe(), this.z1.getIm(),
				this.z2.getRe(), this.z2.getIm(), this.zc.getRe(), this.zc.getIm(), this.alpha);
	}
}