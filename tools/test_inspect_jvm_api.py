import unittest
from inspect_jvm_api import named_class, parse_javap, compare

class JvmApiTest(unittest.TestCase):
    def test_named_filter(self):
        self.assertEqual(named_class("com/nous/ui/Foo$Companion.class"),"com.nous.ui.Foo$Companion")
        self.assertIsNone(named_class("com/nous/ui/Foo$draw$1.class"))
        self.assertIsNone(named_class("org/other/Foo.class"))
        self.assertEqual(named_class("com/kyant/backdrop/Layer.class","com/kyant/backdrop/"),"com.kyant.backdrop.Layer")
        self.assertIsNone(named_class("com/kyant/backdrop/Layer.class"))
    def test_parse_visible_and_descriptors(self):
        text = """Compiled from "Foo.kt"
public final class com.nous.Foo {
  public int count();
    descriptor: ()I
  protected void update();
    descriptor: ()V
}
final class com.nous.Hidden {
  public void nope();
    descriptor: ()V
}
public interface com.nous.Bar {
  public abstract void call();
    descriptor: ()V
}
"""
        result=parse_javap(text)
        self.assertEqual(result["public final class com.nous.Foo"],["protected void update(); descriptor: ()V","public int count(); descriptor: ()I"])
        self.assertNotIn("final class com.nous.Hidden",result)
        self.assertEqual(len(result),2)
    def test_comparison(self):
        old={"schema":1,"classes":{"Foo":["a","b"],"Gone":["x"]}}
        new={"schema":1,"classes":{"Foo":["b","c"],"Added":[]}}
        self.assertEqual(compare(old,new),{"removed_classes":["Gone"],"added_classes":["Added"],"removed_members":{"Foo":["a"]},"added_members":{"Foo":["c"]}})
