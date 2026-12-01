const ALLOWED = [/^\s*eslint-(disable|enable)/, /^\s*@ts-expect-error\b/, /^\/\s*<reference\b/];

export default {
  meta: {
    type: 'suggestion',
    docs: { description: 'Ban code comments; record decisions in docs/adr instead.' },
    messages: {
      noComment: 'No comments. Make the code say it, file an issue for a hack, or write an ADR in docs/adr for a decision.',
    },
    schema: [],
  },
  create(context) {
    return {
      Program() {
        for (const comment of context.sourceCode.getAllComments()) {
          if (ALLOWED.some((re) => re.test(comment.value))) continue;
          context.report({ loc: comment.loc, messageId: 'noComment' });
        }
      },
    };
  },
};
