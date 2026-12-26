package demo.braces;

import java.util.List;

public class Braces
{
  void visit(Object def)
  {
    if (def == null) { return; }
    if (def instanceof List)
      {
        List<?> defs = (List<?>)def;
        int length = defs.size();
        for (int i = 0; i < length; i++)
          {
            visit(defs.get(i));
          }
      }
    else
      {
        record(def);
      }
  }

  void count(Object def)
  {
    if (def == null) { return; }
    if (def instanceof List)
      {
        List<?> defs = (List<?>)def;
        int length = defs.size();
        for (int i = 0; i < length; i++)
          {
            count(defs.get(i));
          }
      }
    total++;
  }

  void record(Object def)
  {
    seen.add(def);
  }

  private int total;
  private List<Object> seen;
}
