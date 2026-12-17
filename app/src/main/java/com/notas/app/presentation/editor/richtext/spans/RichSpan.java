package com.notas.app.presentation.editor.richtext.spans;

/**
 * Marca os spans criados pelo próprio editor. Só eles são salvos e reconhecidos,
 * o que evita que formatação "estranha" (de outros apps) entre na nota.
 */
public interface RichSpan {

    /** Nova instância equivalente (um span não pode ser aplicado em dois trechos ao mesmo tempo). */
    RichSpan copy();
}
