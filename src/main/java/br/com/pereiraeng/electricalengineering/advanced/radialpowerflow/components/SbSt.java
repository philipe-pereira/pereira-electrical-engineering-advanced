package br.com.pereiraeng.electricalengineering.advanced.radialpowerflow.components;

import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

import br.com.pereiraeng.math.Complex;
import br.com.pereiraeng.math.Vec;

/**
 * Classe dos objetos que representam um sistema que deriva a partir de um certo
 * ponto. Ele contém outros {@link ElemRadSist elementos do sistema}
 * 
 * @author Philipe PEREIRA
 *
 */
public class SbSt extends ElemRadSist {

	private LinkedList<ElemRadSist> systemDerivation;

	public SbSt() {
		this.systemDerivation = new LinkedList<ElemRadSist>() {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean add(ElemRadSist element) {
				if (this.size() == 0)
					super.add(element);
				else
					this.add(this.size() - 1, element);
				return true;
			}
		};
		this.systemDerivation.add(new Load());
	}

	private Load getCarga() {
		return (Load) this.systemDerivation.getLast();
	}

	/**
	 * Numerar elementos
	 */
	public void numberSystem() {
		for (int i = 0; i < systemDerivation.size(); i++) {
			ElemRadSist es = systemDerivation.get(i);
			es.setPosition(i + 1, -1);
			if (es instanceof SbSt)
				((SbSt) es).numberSystem();
		}
	}

	// ----------------- GETTER AND SETTER / INTERFACEAMENTO -----------------

	public void setCarga(Complex c) {
		getCarga().setCarga(c);
	}

	public List<ElemRadSist> getList() {
		return this.systemDerivation;
	}

	/**
	 * Função que adiciona um elemento à derivação na penúltima posição
	 * 
	 * @param es elemento de sistema a ser adicionado
	 */
	public void add(ElemRadSist es) {
		this.systemDerivation.add(es);
	}

	public ElemRadSist set(int index, ElemRadSist es) {
		return this.systemDerivation.set(index, es);
	}

	public ElemRadSist get(int index) {
		return this.systemDerivation.get(index);
	}

	public ElemRadSist remove(int index) {
		return this.systemDerivation.remove(index);
	}

	public int size() {
		return this.systemDerivation.size();
	}

	@Override
	public String toString() {
		return "Derivação";
	}

	// ----------------------------- CALCULATIONS -----------------------------

	private transient Complex[][][] mat;

	@Override
	public Complex[][] getMatrix(double f, double sb, double[] vbzbib) {
		// matrizes de cada um dos componentes (exceto a carga z cte que se
		// encontra na ponta)

		this.mat = new Complex[size() - 1][][];

		double[] vbzbib0 = Arrays.copyOf(vbzbib, 3);
		for (int i = 0; i < size() - 1; i++) {
			ElemRadSist es = get(i);
			mat[i] = es.getMatrix(f, sb, vbzbib0);
			if (es instanceof Trfm) {
				// se for um transformador, após ele os valores de base mudam
				// (exceto o da potência de base)
				vbzbib0[0] = ((Trfm) es).getV2();
				vbzbib0[1] = Math.pow(vbzbib0[0], 2) / sb;
				vbzbib0[2] = sb / (Math.sqrt(3) * vbzbib0[0]);
			}
		}

		Complex[][] subSys = Complex.idComplex(2);
		for (int i = 0; i < size() - 1; i++)
			subSys = Vec.mult(mat[i], subSys);

		// carga na ponta do subsistema
		Load c = getCarga();
		// impedância da carga (z = 1/s*)
		Complex zc = Complex.inv(Complex.conj(Complex.mult(1. / sb, c.getValue())));

		// zeq = (dz-b)/(a-cz)
		zc = Complex.div(Complex.sub(Complex.mult(subSys[1][1], zc), subSys[0][1]),
				Complex.sub(subSys[0][0], Complex.mult(subSys[1][0], zc)));

		// | 1 0|
		// |-1/z 1|
		return new Complex[][] { { new Complex(1., 0.), new Complex() },
				{ Complex.mult(-1., Complex.inv(zc)), new Complex(1., 0.) } };
	}

	/**
	 * Função que calcula os fasores de tensão e corrente nos elementos da derivação
	 * 
	 * @param iOut fasor da corrente que sai dessa derivação no sentido direto (ao
	 *             se subtrair o que entra do que sai pelo sentido direto, obtem-se
	 *             a corrente da derivada, que juntamente com a tensão na entrada
	 *             permite calcular as tensões e correntes no interior da derivação)
	 */
	public void solve(Complex iOut) {
		// calcular em todos os elementos da derivação

		Iterator<ElemRadSist> its = systemDerivation.iterator();
		if (iOut != null) {
			// a corrente no começo da derivação é a da entrada menos a da saída
			Complex[] vi0 = new Complex[] { super.viIn[0], Complex.sub(super.viIn[1], iOut) };
			int i = 0;
			while (its.hasNext()) {
				ElemRadSist es = its.next();
				es.setViIn(vi0);
				if (i < this.mat.length)
					vi0 = Vec.transf(this.mat[i], vi0);
				if (es instanceof SbSt)
					((SbSt) es).solve(vi0[1]);
				i++;
			}
		} else {
			// se não achou solução, zera tudo
			while (its.hasNext()) {
				ElemRadSist es = its.next();
				es.setViIn(null);
				if (es instanceof SbSt)
					((SbSt) es).solve(null);
			}
		}
		this.mat = null;
	}

	// ------------------------- DRAWER -------------------------

	@Override
	public void drawObject(Graphics2D g) {
		super.drawObject(g);

		int x0 = super.pos * super.grade.getWidth();

		// se for uma carga no meio do sistema, o traço vai até a outra ponta
		g.drawLine(x0, (int) (super.grade.getHeight() * .4f), x0 + super.grade.getWidth(),
				(int) (super.grade.getHeight() * .4f));

		// conector
		g.drawLine(x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .4f),
				x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .6f));

		// to be continued...
		BasicStroke s = (BasicStroke) g.getStroke();

		g.setStroke(new BasicStroke(s.getLineWidth(), s.getEndCap(), s.getLineJoin(), s.getMiterLimit(),
				new float[] { 3f, 3f }, s.getDashPhase()));
		g.drawLine(x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight() * .6f),
				x0 + super.grade.getWidth() / 2, (int) (super.grade.getHeight()));

		g.setStroke(s);
	}

	// ------------------------- XML -------------------------

	@Override
	public String getXML() {
		Complex c = getCarga().getValue();
		String s = String.format(Locale.US, "<sub name=\"%s\" mod=\"%g\" arg=\"%g\">\n",
				super.name != null ? super.name : "", c.getMod(), c.getArg());
		for (int i = 0; i < this.systemDerivation.size() - 1; i++)
			s += this.systemDerivation.get(i).getXML() + "\n";
		return s + "</sub>";
	}
}
