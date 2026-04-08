package com.example.findtraceroute

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.findtraceroute.Network.TracerouteContainer
import com.example.findtraceroute.Network.TracerouteWithPing
import com.example.findtraceroute.databinding.ActivityMainBinding
import com.example.findtraceroute.databinding.IpTracrountSampleBinding

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "TraceroutePing"
        private const val MAX_TTL = 40
    }

    private lateinit var binding: ActivityMainBinding

    private val traces = mutableListOf<TracerouteContainer>()
    private lateinit var traceAdapter: TraceListAdapter
    private lateinit var tracerouteWithPing: TracerouteWithPing
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }



        tracerouteWithPing = TracerouteWithPing(this)
        traceAdapter = TraceListAdapter(this)

        setupViews()
    }


        private fun setupViews() {
            binding.backButtonUrl.setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }

            binding.btnSearch.setOnClickListener {
                val input = binding.edittextDomain.text.toString().trim()
                if (input.isEmpty()) {
                    Toast.makeText(this, "No Text", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                traces.clear()
                traceAdapter.notifyDataSetChanged()
                startProgressBar()
                hideKeyboard(binding.edittextDomain)

                tracerouteWithPing.executeTraceroute(input, MAX_TTL)
            }

            binding.listViewTrace.adapter = traceAdapter
        }

        fun refreshList(trace: TracerouteContainer) {
            runOnUiThread {
                traces.add(trace)
                traceAdapter.notifyDataSetChanged()
            }
        }

        private fun startProgressBar() {
            binding.progressBarTrace.visibility = View.VISIBLE
        }

        fun stopProgressBar() {
            binding.progressBarTrace.visibility = View.GONE
        }

        private fun hideKeyboard(view: View) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        // Custom Adapter using View Binding
        inner class TraceListAdapter(private val context: Context) : BaseAdapter() {

            override fun getCount(): Int = traces.size

            override fun getItem(position: Int): TracerouteContainer = traces[position]

            override fun getItemId(position: Int): Long = position.toLong()

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val itemBinding: IpTracrountSampleBinding = if (convertView == null) {
                    IpTracrountSampleBinding.inflate(LayoutInflater.from(context), parent, false)
                } else {
                    convertView.tag as IpTracrountSampleBinding
                }

                val currentTrace = getItem(position)

                // Optional: alternating background (both same in original code)
                itemBinding.root.setBackgroundResource(R.drawable.transparent_background)

                // Status icon
                itemBinding.imageTrace.setImageResource(
                    if (currentTrace.isSuccessful()) R.drawable.baseline_check_24
                    else R.drawable.baseline_router_24
                )

                itemBinding.textviewTraceNumber.text = position.inc().toString() // position + 1
                itemBinding.textviewTraceIp.text = "${currentTrace.hostname} (${currentTrace.ip})"
                itemBinding.textviewTraceTime.text = "${currentTrace.ms}ms"

                // Store binding in tag for reuse
                itemBinding.root.tag = itemBinding

                return itemBinding.root
            }
        }
    }