import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OldMainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 第一步：把 XML 布局文件实例化成一群控件对象。
        setContentView(R.layout.activity_old_main)
        // 第二步：从对象堆里找回要改的那个控件，拿到它的引用。
        val label = findViewById<TextView>(R.id.greeting_label)
        // 第三步：把要显示的内容手动写进控件属性。
        label.text = "你好，Android"
    }
}