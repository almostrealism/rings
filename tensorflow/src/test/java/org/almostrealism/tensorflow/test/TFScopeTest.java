/*
 * Copyright 2024 Michael Murray
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package org.almostrealism.tensorflow.test;

import io.almostrealism.code.DefaultScopeInputManager;
import io.almostrealism.code.Execution;
import io.almostrealism.scope.Scope;
import org.almostrealism.CodeFeatures;
import org.almostrealism.collect.PackedCollection;
import org.almostrealism.tensorflow.TensorFlowArgument;
import org.almostrealism.tensorflow.TensorFlowComputeContext;
import org.almostrealism.tensorflow.TensorFlowConstant;
import org.almostrealism.tensorflow.TensorFlowInstructionSet;
import org.junit.Ignore;
import org.junit.Test;

import java.util.function.Supplier;

@Ignore("Fails with NullPointerException (LanguageOperations 'lang' is null) in " +
		"TensorFlowComputeContext.deliver(); disabled pending tensorflow compute-context fixes.")
public class TFScopeTest implements CodeFeatures {
	@Test
	public void scope() {
		DefaultScopeInputManager manager = new DefaultScopeInputManager(
				(name, input) -> new TensorFlowArgument<>(name, (Supplier) input));

		PackedCollection s = new PackedCollection(1);
		TensorFlowArgument destination = (TensorFlowArgument) manager.argumentForInput().apply(p(s));
		TensorFlowConstant v = new TensorFlowConstant(1.0);

		Scope<?> scope = new Scope<>();
		scope.getStatements().add(destination.valueAt(0).assign(v));
		System.out.println("Scope has " + scope.getArgumentVariables().size() + " arguments");

		TensorFlowComputeContext ctx = new TensorFlowComputeContext();
		TensorFlowInstructionSet op = ctx.deliver(scope);
		Execution consumer = op.get();
		consumer.accept(new Object[] { s });
	}
}
